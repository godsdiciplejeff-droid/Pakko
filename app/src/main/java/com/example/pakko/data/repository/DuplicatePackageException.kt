package com.example.pakko.data.repository

class DuplicatePackageException(trackingNumber: String) :
    IllegalStateException("You're already tracking $trackingNumber")
