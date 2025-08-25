import android.os.Parcel
import android.os.Parcelable
import java.util.Date

data class Mchezo(
    var id: String = "",
    var amount: Long = 0,
    var group: String = "",
    var period: Int = 0,
    var status: String = "",
    var userId: String = "",
    var releaseMode: String? = null,
    var autoOption: String? = null,
    val createdDate: Date? = null


) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString() ?: "",
        parcel.readLong(),
        parcel.readString() ?: "",
        parcel.readInt(),
        parcel.readString() ?: "",
        parcel.readString() ?: ""
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(id)
        parcel.writeLong(amount)
        parcel.writeString(group)
        parcel.writeInt(period)
        parcel.writeString(status)
        parcel.writeString(userId)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<Mchezo> {
        override fun createFromParcel(parcel: Parcel): Mchezo {
            return Mchezo(parcel)
        }

        override fun newArray(size: Int): Array<Mchezo?> {
            return arrayOfNulls(size)
        }
    }
}
