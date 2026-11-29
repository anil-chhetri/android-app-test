package com.example.domain.repository

import com.example.domain.model.SystemInfo

interface SystemInfoRepository {
  suspend fun getSystemInfo(): SystemInfo
}
