package com.example.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

object TransactionType {
  const val EXPENSE = "EXPENSE"
  const val INCOME = "INCOME"
}

data class CategoryInfo(
  val id: String,
  val name: String,
  val type: String,
  val icon: ImageVector,
  val color: Color,
  val containerColor: Color,
)

object Categories {
  val expenseCategories: List<CategoryInfo> = listOf(
    CategoryInfo(
      id = "food",
      name = "Ăn uống",
      type = TransactionType.EXPENSE,
      icon = Icons.Rounded.Restaurant,
      color = Color(0xFFEA580C),
      containerColor = Color(0xFFFFEDD5),
    ),
    CategoryInfo(
      id = "transport",
      name = "Di chuyển",
      type = TransactionType.EXPENSE,
      icon = Icons.Rounded.DirectionsBus,
      color = Color(0xFF0284C7),
      containerColor = Color(0xFFE0F2FE),
    ),
    CategoryInfo(
      id = "rent",
      name = "Nhà trọ",
      type = TransactionType.EXPENSE,
      icon = Icons.Rounded.Home,
      color = Color(0xFF7C3AED),
      containerColor = Color(0xFFEDE9FE),
    ),
    CategoryInfo(
      id = "study",
      name = "Học tập",
      type = TransactionType.EXPENSE,
      icon = Icons.Rounded.MenuBook,
      color = Color(0xFF16A34A),
      containerColor = Color(0xFFDCFCE7),
    ),
    CategoryInfo(
      id = "shopping",
      name = "Mua sắm",
      type = TransactionType.EXPENSE,
      icon = Icons.Rounded.ShoppingBag,
      color = Color(0xFFDB2777),
      containerColor = Color(0xFFFCE7F3),
    ),
    CategoryInfo(
      id = "entertainment",
      name = "Giải trí",
      type = TransactionType.EXPENSE,
      icon = Icons.Rounded.SportsEsports,
      color = Color(0xFFD97706),
      containerColor = Color(0xFFFEF3C7),
    ),
    CategoryInfo(
      id = "health",
      name = "Sức khỏe",
      type = TransactionType.EXPENSE,
      icon = Icons.Rounded.MedicalServices,
      color = Color(0xFFDC2626),
      containerColor = Color(0xFFFEE2E2),
    ),
    CategoryInfo(
      id = "utilities",
      name = "Điện/Mạng",
      type = TransactionType.EXPENSE,
      icon = Icons.Rounded.Wifi,
      color = Color(0xFF0D9488),
      containerColor = Color(0xFFCCFBF1),
    ),
    CategoryInfo(
      id = "other_expense",
      name = "Khác",
      type = TransactionType.EXPENSE,
      icon = Icons.Rounded.Category,
      color = Color(0xFF475569),
      containerColor = Color(0xFFF1F5F9),
    ),
  )

  val incomeCategories: List<CategoryInfo> = listOf(
    CategoryInfo(
      id = "allowance",
      name = "Gia đình gửi",
      type = TransactionType.INCOME,
      icon = Icons.Rounded.FamilyRestroom,
      color = Color(0xFF16A34A),
      containerColor = Color(0xFFDCFCE7),
    ),
    CategoryInfo(
      id = "part_time",
      name = "Làm thêm",
      type = TransactionType.INCOME,
      icon = Icons.Rounded.Work,
      color = Color(0xFF0D9488),
      containerColor = Color(0xFFCCFBF1),
    ),
    CategoryInfo(
      id = "scholarship",
      name = "Học bổng",
      type = TransactionType.INCOME,
      icon = Icons.Rounded.School,
      color = Color(0xFF0284C7),
      containerColor = Color(0xFFE0F2FE),
    ),
    CategoryInfo(
      id = "freelance",
      name = "Freelance",
      type = TransactionType.INCOME,
      icon = Icons.Rounded.Laptop,
      color = Color(0xFF7C3AED),
      containerColor = Color(0xFFEDE9FE),
    ),
    CategoryInfo(
      id = "gift",
      name = "Thưởng/Quà",
      type = TransactionType.INCOME,
      icon = Icons.Rounded.CardGiftcard,
      color = Color(0xFFD97706),
      containerColor = Color(0xFFFEF3C7),
    ),
    CategoryInfo(
      id = "other_income",
      name = "Thu khác",
      type = TransactionType.INCOME,
      icon = Icons.Rounded.Payments,
      color = Color(0xFF475569),
      containerColor = Color(0xFFF1F5F9),
    ),
  )

  private val allById: Map<String, CategoryInfo> =
    (expenseCategories + incomeCategories).associateBy { it.id }

  fun forType(type: String): List<CategoryInfo> =
    if (type == TransactionType.INCOME) incomeCategories else expenseCategories

  fun findById(id: String): CategoryInfo =
    allById[id] ?: expenseCategories.last()
}
