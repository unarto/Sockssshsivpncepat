package com.sivpn.core.config

import java.io.File
import java.io.FileOutputStream
import java.io.IOException

object ConfigWriter {

    fun writeConfigFile(cacheDir: File, config: TunnelConfig): File {
        val file = File(cacheDir, "tproxy.conf")
        val content = ConfigBuilder.generateYamlContent(config)
        try {
            if (!file.exists()) {
                file.createNewFile()
            }
            FileOutputStream(file, false).use { fos ->
                fos.write(content.toByteArray(Charsets.UTF_8))
            }
        } catch (e: IOException) {
            throw IOException("Failed to write tunnel configuration file", e)
        }
        return file
    }
}
