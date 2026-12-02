package com.pustovit.marky.core.files

import com.pustovit.marky.core.domain.Error

enum class FileSaveError : Error {
    /** The system save dialog could not be opened. */
    Unavailable,

    /** The user picked a location, and writing the bytes failed. */
    WriteFailed,
}
