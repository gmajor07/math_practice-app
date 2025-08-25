package com.example.account

import android.os.Parcel
import android.os.Parcelable

data class User(
    val lastReleaseOrder: Int = 0,
    var email: String = "",
    var password: String = "",
    var username: String = "",
    var firstName: String = "",
    var lastName: String = "",
    var gender: String = "",
    var group: String = "",
    var id: String = "",
    var nidaId: String = "",
    var phone: String = "",
    var role: String = "",
    val cashStatus: Long = 0,
    val status: Int = 0,
    val groups: List<String> = listOf(), // Add this line if not present
    val receivedStatus: Boolean = false // Default value to ensure no-argument constructor works
) : Parcelable {
    // No-argument constructor
    constructor() : this(
        lastReleaseOrder = 0,
        email = "",
        password = "",
        username = "",
        firstName = "",
        lastName = "",
        gender = "",
        group = "",
        id = "",
        nidaId = "",
        phone = "",
        role = "",
        cashStatus = 0,
        status = 0,
        receivedStatus = false
    )

    constructor(parcel: Parcel) : this(
        lastReleaseOrder = parcel.readInt(),
        email = parcel.readString() ?: "",
        password = parcel.readString() ?: "",
        username = parcel.readString() ?: "",
        firstName = parcel.readString() ?: "",
        lastName = parcel.readString() ?: "",
        gender = parcel.readString() ?: "",
        group = parcel.readString() ?: "",
        id = parcel.readString() ?: "",
        nidaId = parcel.readString() ?: "",
        phone = parcel.readString() ?: "",
        role = parcel.readString() ?: "",
        cashStatus = parcel.readLong(),
        status = parcel.readInt(),
        receivedStatus = parcel.readByte() != 0.toByte()
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(lastReleaseOrder)
        parcel.writeString(email)
        parcel.writeString(password)
        parcel.writeString(username)
        parcel.writeString(firstName)
        parcel.writeString(lastName)
        parcel.writeString(gender)
        parcel.writeString(group)
        parcel.writeString(id)
        parcel.writeString(nidaId)
        parcel.writeString(phone)
        parcel.writeString(role)
        parcel.writeLong(cashStatus)
        parcel.writeInt(status)
        parcel.writeByte(if (receivedStatus) 1 else 0)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<User> {
        override fun createFromParcel(parcel: Parcel): User {
            return User(parcel)
        }

        override fun newArray(size: Int): Array<User?> {
            return arrayOfNulls(size)
        }
    }
}
