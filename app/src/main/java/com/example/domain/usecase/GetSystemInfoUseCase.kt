package com.example.domain.usecase

import com.example.domain.model.SystemInfo
import com.example.domain.repository.SystemInfoRepository

class GetSystemInfoUseCase(
  private val repository: SystemInfoRepository,
) {
  suspend operator fun invoke(): SystemInfo = repository.getSystemInfo()
}
