package com.wanontech.dimo.update

import io.github.aakira.napier.Napier
import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.request
import io.ktor.http.isSuccess

interface UpdateRepository {
  suspend fun listUpdates(): List<UpdateInfo>
}

class DefaultUpdateRepository : UpdateRepository {
  override suspend fun listUpdates(): List<UpdateInfo> {
    val response: HttpResponse = UpdaterService.listReleases()
    if (!response.status.isSuccess()) {
      Napier.e("updater list error status=${response.status} url=${response.request.url}")
      error("Updater endpoint returned ${response.status}")
    }
    return response.body()
  }
}
