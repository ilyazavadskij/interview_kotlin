package kt.interview.http

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.http.content.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.util.pipeline.PipelineContext
import io.ktor.util.pipeline.PipelineInterceptor

typealias Handler = PipelineInterceptor<Unit, ApplicationCall>

inline fun <reified REQ : Any, reified RESP : Any> requestHandler(
    crossinline block: suspend PipelineContext<Unit, ApplicationCall>.(REQ) -> RESP
): Handler = {
    val request: REQ =
        when (REQ::class) {
            Unit::class -> Unit as REQ
            else -> call.receive()
        }

    val response = block(request)

    if (RESP::class == Unit::class) {
        call.respond(HttpStatusCodeContent(HttpStatusCode.OK))
    } else {
        call.respond(response)
    }
}
