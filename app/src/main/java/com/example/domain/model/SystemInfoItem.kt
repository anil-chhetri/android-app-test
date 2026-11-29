package com.example.domain.model

data class SystemInfoItem(
  val key: InfoFieldKey,
  val value: String,
  val category: InfoCategory,
  val isAvailable: Boolean? = null,
)
