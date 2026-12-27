package com.example.common

import javax.inject.Qualifier

@Qualifier
@Retention(value = AnnotationRetention.RUNTIME)
annotation class Dispatcher(val niaCloneDispatcher: NiaCloneDispatcher)

enum class NiaCloneDispatcher {
    Default,
    IO
}