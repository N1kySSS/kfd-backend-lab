package io.github.nikysss.hospital.exception

import jakarta.servlet.http.HttpServletRequest
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.method.annotation.HandlerMethodValidationException
import org.springframework.web.servlet.resource.NoResourceFoundException
import java.net.URI

@RestControllerAdvice
class GlobalExceptionHandler {
    private val log = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    private fun problem(
        status: HttpStatus,
        type: String,
        title: String,
        detail: String,
        request: HttpServletRequest
    ): ProblemDetail {
        val result = ProblemDetail.forStatusAndDetail(status, detail)

        result.type = URI.create("/problems/$type")
        result.title = title
        result.instance = URI.create(request.requestURI)

        return result
    }

    @ExceptionHandler(ApiException::class)
    fun handleApi(e: ApiException, request: HttpServletRequest): ProblemDetail {
        return problem(e.status, e.problemType, e.title, e.message ?: "", request)
    }

    @ExceptionHandler(
        MethodArgumentNotValidException::class,
        HandlerMethodValidationException::class,
        HttpMessageNotReadableException::class,
        MethodArgumentTypeMismatchException::class,
        NoResourceFoundException::class,
        HttpRequestMethodNotSupportedException::class
    )
    fun handleBadRequest(e: Exception, request: HttpServletRequest): ProblemDetail {
        return problem(
            HttpStatus.BAD_REQUEST,
            "validation-error",
            "Validation error",
            "Неверные данные в запросе",
            request
        )
    }

    @ExceptionHandler(Exception::class)
    fun handleOther(e: Exception, request: HttpServletRequest): ProblemDetail {
        log.error("Внутренний сбой", e)

        return problem(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "internal-error",
            "Internal server error",
            "Внутренняя ошибка сервиса",
            request
        )
    }
}
