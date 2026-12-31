package com.example.pakko.data.remote.api

import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.parameter

/** PostgREST query helpers, e.g. `?user_id=eq.<id>&select=*`. */

fun HttpRequestBuilder.select(columns: String = "*") = parameter("select", columns)

fun HttpRequestBuilder.eq(column: String, value: Any) = parameter(column, "eq.$value")
