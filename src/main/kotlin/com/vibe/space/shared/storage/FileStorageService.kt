package com.vibe.space.shared.storage

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

@Service
class FileStorageService(
    @Value("\${file.upload.directory:uploads}")
    private val uploadDirectory: String,

    @Value("\${file.upload.base-url:http://localhost:8081}")
    private val baseUrl: String
) {

    private val uploadPath: Path = Paths.get(uploadDirectory).toAbsolutePath().normalize()

    init {
        try {
            Files.createDirectories(uploadPath)
        } catch (ex: Exception) {
            throw FileStorageException("Failed to create upload directory", ex)
        }
    }

    /**
     * 파일을 저장하고 접근 가능한 URL을 반환합니다
     */
    fun storeFile(file: MultipartFile, subDirectory: String = "general"): String {
        val originalFilename = file.originalFilename
            ?: throw FileStorageException("File must have a name")

        // 파일 이름 검증
        if (originalFilename.contains("..")) {
            throw FileStorageException("Invalid file path: $originalFilename")
        }

        // 파일 확장자 확인
        val fileExtension = getFileExtension(originalFilename)
        validateFileExtension(fileExtension)

        // 고유한 파일명 생성: timestamp_uuid.extension
        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
        val uniqueId = UUID.randomUUID().toString().substring(0, 8)
        val newFilename = "${timestamp}_${uniqueId}.${fileExtension}"

        // 서브 디렉토리 생성 (예: uploads/products/)
        val targetDirectory = uploadPath.resolve(subDirectory)
        Files.createDirectories(targetDirectory)

        // 파일 저장
        val targetLocation = targetDirectory.resolve(newFilename)
        try {
            Files.copy(file.inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING)
        } catch (ex: IOException) {
            throw FileStorageException("Failed to store file: $newFilename", ex)
        }

        // 접근 가능한 URL 반환 (예: http://localhost:8081/uploads/products/20240115_123456_abcd1234.jpg)
        return "$baseUrl/uploads/$subDirectory/$newFilename"
    }

    /**
     * 여러 파일을 저장하고 URL 목록을 반환합니다
     */
    fun storeFiles(files: List<MultipartFile>, subDirectory: String = "general"): List<String> {
        return files.map { storeFile(it, subDirectory) }
    }

    /**
     * URL에서 파일 경로를 추출하여 파일을 삭제합니다
     */
    fun deleteFileByUrl(fileUrl: String): Boolean {
        try {
            // URL에서 경로 추출 (예: http://localhost:8081/uploads/products/file.jpg -> uploads/products/file.jpg)
            val relativePath = fileUrl.substringAfter("/uploads/")
            val filePath = uploadPath.resolve(relativePath)

            if (Files.exists(filePath)) {
                Files.delete(filePath)
                return true
            }
        } catch (ex: Exception) {
            throw FileStorageException("Failed to delete file: $fileUrl", ex)
        }
        return false
    }

    /**
     * 여러 파일을 삭제합니다
     */
    fun deleteFiles(fileUrls: List<String>) {
        fileUrls.forEach { deleteFileByUrl(it) }
    }

    /**
     * 파일 확장자 추출
     */
    private fun getFileExtension(filename: String): String {
        val lastDotIndex = filename.lastIndexOf('.')
        return if (lastDotIndex > 0) {
            filename.substring(lastDotIndex + 1).lowercase()
        } else {
            ""
        }
    }

    /**
     * 허용된 파일 확장자인지 검증
     */
    private fun validateFileExtension(extension: String) {
        val allowedExtensions = setOf(
            "jpg", "jpeg", "png", "gif", "webp", "svg",
            "pdf", "zip", "rar",
            "mp4", "mov", "avi",
            "mp3", "wav"
        )

        if (extension !in allowedExtensions) {
            throw FileStorageException("File type not allowed: $extension")
        }
    }
}

/**
 * 파일 저장 관련 예외
 */
class FileStorageException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)