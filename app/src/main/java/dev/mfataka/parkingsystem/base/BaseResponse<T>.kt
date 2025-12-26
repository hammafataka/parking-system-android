package dev.mfataka.parkingsystem.base

data class BaseResponse<T>(
    val result: String,
    val resultMessage: String,
    val data: T? = null
) {
    val isFailed = result.uppercase() == "FAILED"

    val isOK = result.uppercase() == "OK"
}
