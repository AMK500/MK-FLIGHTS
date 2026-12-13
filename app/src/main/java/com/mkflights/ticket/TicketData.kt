package com.mkflights.ticket

import android.content.Context

data class PassengerEntry(
    val fullName: String = "",
    val passportNumber: String = ""
)

data class TicketData(
    // Variable details (marked in green)
    val pnr: String = "70UKFL",
    val flightPrefix: String = "1. Flight",
    val flightDate: String = "Tue, 08 December 2026",
    val airlineFlight: String = "AirArabia E5988",
    val fareClass: String = "ECONOMY",
    val originCode: String = "SAW",
    val originCity: String = "İstanbul (Main T)",
    val departureTime: String = "13:15",
    val duration: String = "2H 20M",
    val stopType: String = "DIRECT",
    val destinationCode: String = "CAI",
    val destinationCity: String = "Cairo (T1 Hall 3)",
    val arrivalTime: String = "14:35",
    val fullName: String = "SALEH ABDALLA MOHAMED ABDALLA",
    val passportNumber: String = "A38231348",
    val passengers: List<PassengerEntry> = listOf(
        PassengerEntry("SALEH ABDALLA MOHAMED ABDALLA", "A38231348")
    ),
    val eTicketNumber: String = "5142390831657",
    val bookingDate: String = "06 December 2026",
    val pinCode: String = "071031211622",
    val baggageAllowance: String = "3 kg Under Seat (1 Personal Item) • 7 kg Cabin Baggage • 40 kg Checked Baggage (Total in 2 Pieces)",
    val noticeAirport: String = "Sabiha Gökçen International Airport (SAW - Main T)",
    val noticeHours: String = "3",
    val noticeTime: String = "",

    // Fixed / template details (marked in blue)
    val logoTopText: String = "MK",
    val logoBottomText: String = "FLIGHTS",
    val brandTitle: String = "MK FLIGHTS",
    val brandSubtitle: String = "ELECTRONIC TICKET & ITINERARY",
    val pnrBoxLabel: String = "BOOKING REFERENCE (PNR)",
    val sectionItineraryTitle: String = "FLIGHT ITINERARY",
    val durationPrefix: String = "DURATION:",
    val sectionPassengerTitle: String = "PASSENGER DETAILS",
    val tableHeaderField: String = "FIELD",
    val tableHeaderInfo: String = "INFORMATION",
    val labelFullName: String = "FULL NAME",
    val labelPassport: String = "PASSPORT NUMBER",
    val labelETicket: String = "E-TICKET NUMBER",
    val labelBookingDate: String = "BOOKING DATE",
    val labelPinCode: String = "PIN CODE",
    val labelBaggage: String = "BAGGAGE ALLOWANCE",
    val noticePrefix: String = "IMPORTANT TRAVEL INFORMATION:",
    val noticeBeforeAirport: String = "Please present this electronic ticket along with your valid passport at the airport check-in counter. You must be at",
    val noticeBetweenAirportAndHours: String = "at least",
    val noticeBetweenHoursAndTime: String = "hours prior to your scheduled departure time",
    val footerBrandPrefix: String = "MK Flights — Electronic Ticket",
    val footerPageText: String = "Page 1 of 1"
) {
    companion object {
        private const val PREFS_NAME = "mk_flights_fixed_prefs"

        fun sample1(context: Context): TicketData {
            return loadFixedInto(context, TicketData())
        }

        fun sample2(context: Context): TicketData {
            return loadFixedInto(
                context,
                TicketData(
                    pnr = "55GEGL",
                    flightPrefix = "1. Flight",
                    flightDate = "Sat, 05 December 2026",
                    airlineFlight = "AJet VF392",
                    fareClass = "BASIC",
                    originCode = "CAI",
                    originCity = "Cairo",
                    departureTime = "14:05",
                    duration = "2H 30M",
                    stopType = "DIRECT",
                    destinationCode = "SAW",
                    destinationCity = "İstanbul",
                    arrivalTime = "17:35",
                    fullName = "SALEH ABDALLA MOHAMED ABDALLA",
                    passportNumber = "",
                    eTicketNumber = "",
                    bookingDate = "",
                    pinCode = "",
                    baggageAllowance = "4 kg Under Seat • 0 kg Cabin Baggage • 32 kg Checked Baggage",
                    noticeAirport = "Cairo International Airport",
                    noticeHours = "3",
                    noticeTime = ""
                )
            )
        }

        fun loadFixedInto(context: Context, base: TicketData): TicketData {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return base.copy(
                logoTopText = prefs.getString("logoTopText", base.logoTopText) ?: base.logoTopText,
                logoBottomText = prefs.getString("logoBottomText", base.logoBottomText) ?: base.logoBottomText,
                brandTitle = prefs.getString("brandTitle", base.brandTitle) ?: base.brandTitle,
                brandSubtitle = prefs.getString("brandSubtitle", base.brandSubtitle) ?: base.brandSubtitle,
                pnrBoxLabel = prefs.getString("pnrBoxLabel", base.pnrBoxLabel) ?: base.pnrBoxLabel,
                sectionItineraryTitle = prefs.getString("sectionItineraryTitle", base.sectionItineraryTitle) ?: base.sectionItineraryTitle,
                durationPrefix = prefs.getString("durationPrefix", base.durationPrefix) ?: base.durationPrefix,
                sectionPassengerTitle = prefs.getString("sectionPassengerTitle", base.sectionPassengerTitle) ?: base.sectionPassengerTitle,
                tableHeaderField = prefs.getString("tableHeaderField", base.tableHeaderField) ?: base.tableHeaderField,
                tableHeaderInfo = prefs.getString("tableHeaderInfo", base.tableHeaderInfo) ?: base.tableHeaderInfo,
                labelFullName = prefs.getString("labelFullName", base.labelFullName) ?: base.labelFullName,
                labelPassport = prefs.getString("labelPassport", base.labelPassport) ?: base.labelPassport,
                labelETicket = prefs.getString("labelETicket", base.labelETicket) ?: base.labelETicket,
                labelBookingDate = prefs.getString("labelBookingDate", base.labelBookingDate) ?: base.labelBookingDate,
                labelPinCode = prefs.getString("labelPinCode", base.labelPinCode) ?: base.labelPinCode,
                labelBaggage = prefs.getString("labelBaggage", base.labelBaggage) ?: base.labelBaggage,
                noticePrefix = prefs.getString("noticePrefix", base.noticePrefix) ?: base.noticePrefix,
                noticeBeforeAirport = prefs.getString("noticeBeforeAirport", base.noticeBeforeAirport) ?: base.noticeBeforeAirport,
                noticeBetweenAirportAndHours = prefs.getString("noticeBetweenAirportAndHours", base.noticeBetweenAirportAndHours) ?: base.noticeBetweenAirportAndHours,
                noticeBetweenHoursAndTime = prefs.getString("noticeBetweenHoursAndTime", base.noticeBetweenHoursAndTime) ?: base.noticeBetweenHoursAndTime,
                footerBrandPrefix = prefs.getString("footerBrandPrefix", base.footerBrandPrefix) ?: base.footerBrandPrefix,
                footerPageText = prefs.getString("footerPageText", base.footerPageText) ?: base.footerPageText
            )
        }

        fun saveFixed(context: Context, data: TicketData) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().apply {
                putString("logoTopText", data.logoTopText)
                putString("logoBottomText", data.logoBottomText)
                putString("brandTitle", data.brandTitle)
                putString("brandSubtitle", data.brandSubtitle)
                putString("pnrBoxLabel", data.pnrBoxLabel)
                putString("sectionItineraryTitle", data.sectionItineraryTitle)
                putString("durationPrefix", data.durationPrefix)
                putString("sectionPassengerTitle", data.sectionPassengerTitle)
                putString("tableHeaderField", data.tableHeaderField)
                putString("tableHeaderInfo", data.tableHeaderInfo)
                putString("labelFullName", data.labelFullName)
                putString("labelPassport", data.labelPassport)
                putString("labelETicket", data.labelETicket)
                putString("labelBookingDate", data.labelBookingDate)
                putString("labelPinCode", data.labelPinCode)
                putString("labelBaggage", data.labelBaggage)
                putString("noticePrefix", data.noticePrefix)
                putString("noticeBeforeAirport", data.noticeBeforeAirport)
                putString("noticeBetweenAirportAndHours", data.noticeBetweenAirportAndHours)
                putString("noticeBetweenHoursAndTime", data.noticeBetweenHoursAndTime)
                putString("footerBrandPrefix", data.footerBrandPrefix)
                putString("footerPageText", data.footerPageText)
                apply()
            }
        }

        fun resetFixed(context: Context) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().clear().apply()
        }
    }
}
