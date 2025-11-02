package com.example.mobile_dev_project.data.util

import java.io.*
import java.util.zip.ZipFile

/**
 * UnzipUtils class extracts files and sub-directories of a standard zip file to
 * a destination directory.
 * 
 * Source: https://gist.github.com/NitinPraksash9911/dea21ec4b8ae7df068f8f891187b6d1e
 * Copyright 2020 Nitin Prakash
 * Licensed under the Apache License, Version 2.0
 */
object UnzipUtils {
    /**
     * @param zipFilePath The ZIP file to extract
     * @param destDirectory The destination directory where files will be extracted
     * @throws IOException if extraction fails
     */
    @Throws(IOException::class)
    fun unzip(zipFilePath: File, destDirectory: String) {
        File(destDirectory).run {
            if (!exists()) {
                mkdirs()
            }
        }

        ZipFile(zipFilePath).use { zip ->
            zip.entries().asSequence().forEach { entry ->
                zip.getInputStream(entry).use { input ->
                    val filePath = destDirectory + File.separator + entry.name

                    if (!entry.isDirectory) {
                        // if the entry is a file, extracts it
                        extractFile(input, filePath)
                    } else {
                        // if the entry is a directory, make the directory
                        val dir = File(filePath)
                        dir.mkdir()
                    }
                }
            }
        }
    }

    /**
     * Extracts a zip entry (file entry)
     * @param inputStream The input stream from the ZIP file
     * @param destFilePath The destination file path where the entry will be extracted
     * @throws IOException if file extraction fails
     */
    @Throws(IOException::class)
    private fun extractFile(inputStream: InputStream, destFilePath: String) {
        val destFile = File(destFilePath)
        // Create parent directories if they don't exist (handles nested paths in ZIP)
        destFile.parentFile?.mkdirs()
        
        val bos = BufferedOutputStream(FileOutputStream(destFilePath))
        val bytesIn = ByteArray(BUFFER_SIZE)
        var read: Int
        while (inputStream.read(bytesIn).also { read = it } != -1) {
            bos.write(bytesIn, 0, read)
        }
        bos.close()
    }

    /**
     * Size of the buffer to read/write data
     */
    private const val BUFFER_SIZE = 4096
}

