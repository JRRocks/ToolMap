package android.os

/** Stand-ins with the names of Android's classes, absent from the JVM. */
class DeadSystemException : Exception("dead system")

class DeadSystemRuntimeException : RuntimeException()
