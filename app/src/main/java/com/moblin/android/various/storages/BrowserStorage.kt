package com.moblin.android.various.storages

const val browserStorageDirectory = "Browser"

typealias BrowserStorage = FileStorage
fun BrowserStorage(): FileStorage = FileStorage(browserStorageDirectory)
