package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.TransactionEntity
import com.example.ui.theme.FinanceTheme
import com.example.util.Categories
import com.example.util.DateUtils
import com.example.util.Formatters
import com.example.util.TransactionType
import com.example.util.Validation

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionFormScreen(
  editingTxId: Long?,
  defaultType: String,
  loadTransaction: suspend (Long) -> TransactionEntity?,
  onSave: (
    editingId: Long?,
    type: String,
    amount: Long,
    categoryId: String,
    dateEpochDay: Long,
    note: String,
    onDone: () -> Unit,
  ) -> Unit,
  onDelete: (Long, () -> Unit) -> Unit,
  onNavigateBack: () -> Unit,
) {
  val isEditMode = editingTxId != null && editingTxId > 0L

  var type by rememberSaveable {
    mutableStateOf(
      if (defaultType == TransactionType.INCOME) TransactionType.INCOME else TransactionType.EXPENSE
    )
  }
  var amountDigits by rememberSaveable { mutableStateOf("") }
  var selectedCategoryId by rememberSaveable {
    mutableStateOf(Categories.forType(type).first().id)
  }
  var selectedEpochDay by rememberSaveable { mutableLongStateOf(DateUtils.todayEpochDay()) }
  var note by rememberSaveable { mutableStateOf("") }

  var initialized by rememberSaveable(editingTxId) { mutableStateOf(!isEditMode) }
  var amountError by remember { mutableStateOf<String?>(null) }
  var categoryError by remember { mutableStateOf<String?>(null) }
  var showDatePicker by remember { mutableStateOf(false) }
  var showDeleteConfirm by remember { mutableStateOf(false) }
  var isSaving by remember { mutableStateOf(false) }

  LaunchedEffect(editingTxId) {
    if (isEditMode && !initialized) {
      val existing = loadTransaction(editingTxId)
      if (existing != null) {
        type = existing.type
        amountDigits = existing.amount.toString()
        selectedCategoryId = existing.categoryId
        selectedEpochDay = existing.dateEpochDay
        note = existing.note
      }
      initialized = true
    }
  }

  val availableCategories = Categories.forType(type)

  if (showDatePicker) {
    val datePickerState = rememberDatePickerState(
      initialSelectedDateMillis = DateUtils.epochDayToMillisUtc(selectedEpochDay)
    )
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let { millis ->
              selectedEpochDay = DateUtils.millisUtcToEpochDay(millis)
            }
            showDatePicker = false
          },
          modifier = Modifier.testTag("date_picker_confirm"),
        ) {
          Text("Chọn")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) {
          Text("Hủy")
        }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  }

  if (showDeleteConfirm && editingTxId != null) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirm = false },
      title = { Text("Xác nhận xóa") },
      text = { Text("Bạn có chắc muốn xóa giao dịch này không?") },
      confirmButton = {
        Button(
          onClick = {
            showDeleteConfirm = false
            onDelete(editingTxId, onNavigateBack)
          },
          colors = ButtonDefaults.buttonColors(containerColor = FinanceTheme.colors.expense),
          modifier = Modifier.testTag("form_confirm_delete"),
        ) {
          Text("Xóa")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteConfirm = false }) {
          Text("Hủy")
        }
      },
    )
  }

  fun submit() {
    if (isSaving) return
    val aErr = Validation.validateAmount(amountDigits)
    val cErr = if (selectedCategoryId.isBlank() || availableCategories.none { it.id == selectedCategoryId }) {
      "Vui lòng chọn danh mục."
    } else {
      null
    }
    amountError = aErr
    categoryError = cErr
    if (aErr != null || cErr != null) return

    val amount = Validation.parseAmountDigits(amountDigits) ?: return
    isSaving = true
    onSave(editingTxId, type, amount, selectedCategoryId, selectedEpochDay, note) {
      isSaving = false
      onNavigateBack()
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = if (isEditMode) "Sửa giao dịch" else "Thêm giao dịch",
            style = MaterialTheme.typography.titleLarge,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.testTag("form_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Quay lại",
            )
          }
        },
        actions = {
          if (isEditMode) {
            IconButton(
              onClick = { showDeleteConfirm = true },
              modifier = Modifier.testTag("form_delete_icon"),
            ) {
              Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Xóa giao dịch",
                tint = FinanceTheme.colors.expense,
              )
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background,
        ),
      )
    },
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .imePadding(),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = 560.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Chọn Chi tiêu / Thu nhập
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            TypeToggleTab(
              label = "Chi tiêu",
              selected = type == TransactionType.EXPENSE,
              selectedColor = FinanceTheme.colors.expense,
              onClick = {
                type = TransactionType.EXPENSE
                if (Categories.forType(TransactionType.EXPENSE).none { it.id == selectedCategoryId }) {
                  selectedCategoryId = Categories.expenseCategories.first().id
                }
                categoryError = null
              },
              modifier = Modifier
                .weight(1f)
                .testTag("form_type_expense"),
            )
            TypeToggleTab(
              label = "Thu nhập",
              selected = type == TransactionType.INCOME,
              selectedColor = FinanceTheme.colors.income,
              onClick = {
                type = TransactionType.INCOME
                if (Categories.forType(TransactionType.INCOME).none { it.id == selectedCategoryId }) {
                  selectedCategoryId = Categories.incomeCategories.first().id
                }
                categoryError = null
              },
              modifier = Modifier
                .weight(1f)
                .testTag("form_type_income"),
            )
          }
        }

        // Nhập số tiền VNĐ
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "Số tiền (VNĐ)",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
              value = amountDigits,
              onValueChange = { raw ->
                val filtered = raw.filter { it.isDigit() }.take(12)
                amountDigits = filtered
                amountError = null
              },
              placeholder = { Text("0") },
              suffix = {
                Text(
                  text = "đ",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
              },
              supportingText = {
                val err = amountError
                if (err != null) {
                  Text(err)
                } else {
                  val parsed = Validation.parseAmountDigits(amountDigits)
                  Text(
                    text = if (parsed != null && parsed > 0L) {
                      "Hiển thị: ${Formatters.formatVnd(parsed)}"
                    } else {
                      "Nhập số tiền lớn hơn 0 đ"
                    }
                  )
                }
              },
              isError = amountError != null,
              singleLine = true,
              textStyle = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
              shape = RoundedCornerShape(16.dp),
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("form_amount_input"),
            )

            // Gợi ý nhanh số tiền sinh viên
            val quickAmounts = if (type == TransactionType.EXPENSE) {
              listOf(25_000L, 50_000L, 100_000L, 200_000L)
            } else {
              listOf(500_000L, 1_000_000L, 2_000_000L, 3_000_000L)
            }
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              quickAmounts.forEach { preset ->
                OutlinedButton(
                  onClick = {
                    amountDigits = preset.toString()
                    amountError = null
                  },
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.testTag("quick_amount_$preset"),
                ) {
                  Text(
                    text = Formatters.formatVndShort(preset),
                    style = MaterialTheme.typography.labelMedium,
                  )
                }
              }
            }
          }
        }

        // Chọn danh mục
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "Danh mục *",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              availableCategories.chunked(3).forEach { rowItems ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  rowItems.forEach { cat ->
                    val selected = cat.id == selectedCategoryId
                    Surface(
                      modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                          selectedCategoryId = cat.id
                          categoryError = null
                        }
                        .testTag("category_chip_${cat.id}"),
                      shape = RoundedCornerShape(16.dp),
                      color = if (selected) cat.containerColor else MaterialTheme.colorScheme.surfaceContainerLow,
                      border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) cat.color else MaterialTheme.colorScheme.outlineVariant,
                      ),
                    ) {
                      Column(
                        modifier = Modifier
                          .fillMaxWidth()
                          .padding(vertical = 12.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        Icon(
                          imageVector = cat.icon,
                          contentDescription = cat.name,
                          tint = cat.color,
                          modifier = Modifier.size(22.dp),
                        )
                        Text(
                          text = cat.name,
                          style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                          ),
                          color = if (selected) cat.color else MaterialTheme.colorScheme.onSurface,
                          textAlign = TextAlign.Center,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                    }
                  }
                  repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                  }
                }
              }
            }

            if (categoryError != null) {
              Text(
                text = categoryError.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
              )
            }
          }
        }

        // Ngày & Ghi chú
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "Ngày giao dịch *",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { showDatePicker = true }
                .testTag("form_date_picker_button"),
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surfaceContainerLow,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    text = Formatters.formatDate(selectedEpochDay),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
                Text(
                  text = "Thay đổi",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }

            OutlinedTextField(
              value = note,
              onValueChange = { note = it.take(150) },
              label = { Text("Ghi chú (không bắt buộc)") },
              placeholder = { Text("Ví dụ: Cơm trưa căng tin, tiền xe buýt...") },
              leadingIcon = { Icon(Icons.Rounded.EditNote, contentDescription = null) },
              shape = RoundedCornerShape(16.dp),
              maxLines = 3,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("form_note_input"),
            )
          }
        }

        // Nút lưu
        Button(
          onClick = ::submit,
          enabled = !isSaving,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("form_save_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = if (isEditMode) "Cập nhật giao dịch" else "Lưu giao dịch",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          )
        }

        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}

@Composable
private fun TypeToggleTab(
  label: String,
  selected: Boolean,
  selectedColor: androidx.compose.ui.graphics.Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .height(48.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(14.dp),
    color = if (selected) selectedColor else androidx.compose.ui.graphics.Color.Transparent,
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = label,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = if (selected) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
