package com.mkflights.ticket

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.google.android.material.button.MaterialButton
import com.mkflights.ticket.databinding.ActivityMainBinding
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var fixedExpanded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applySystemBarInsets()

        binding.tvAppVersion.text = "منشئ التذاكر الإلكترونية • v${BuildConfig.VERSION_NAME}"

        populateForm(TicketData.sample1(this))
        enableSelectAllOnFocus(binding.root)
        setupListeners()

        // Silent auto-check for GitHub updates on launch
        AppUpdater.checkForUpdates(this, silentIfUpToDate = true)
    }

    private fun enableSelectAllOnFocus(view: View) {
        if (view is EditText) {
            view.setSelectAllOnFocus(true)
        } else if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                enableSelectAllOnFocus(view.getChildAt(i))
            }
        }
    }

    private fun applySystemBarInsets() {
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false
        val headerBaseTop = binding.topHeader.paddingTop
        val bottomBaseBottom = binding.bottomActionBar.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            binding.topHeader.updatePadding(top = headerBaseTop + bars.top)
            binding.bottomActionBar.updatePadding(bottom = bottomBaseBottom + maxOf(bars.bottom, ime.bottom))
            insets
        }
    }

    private fun setupListeners() {
        binding.btnCheckUpdate.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.btnClear.setOnClickListener {
            clearVariableFields()
            Toast.makeText(this, "تم مسح التفاصيل المتغيرة", Toast.LENGTH_SHORT).show()
        }

        binding.fixedHeaderToggle.setOnClickListener {
            fixedExpanded = !fixedExpanded
            binding.fixedFieldsContainer.visibility = if (fixedExpanded) View.VISIBLE else View.GONE
            binding.tvFixedToggleState.text = if (fixedExpanded) "إخفاء ▲" else "تعديل ▼"
        }

        binding.btnSaveFixed.setOnClickListener {
            val data = readForm()
            TicketData.saveFixed(this, data)
            Toast.makeText(this, "تم حفظ التفاصيل الثابتة بنجاح", Toast.LENGTH_SHORT).show()
        }

        binding.btnResetFixed.setOnClickListener {
            TicketData.resetFixed(this)
            val defaults = TicketData()
            populateFixedFields(defaults)
            Toast.makeText(this, "تمت استعادة التفاصيل الثابتة الافتراضية", Toast.LENGTH_SHORT).show()
        }

        binding.btnAddPassenger.setOnClickListener {
            val row = addPassengerRow("", "")
            row.findViewById<EditText>(R.id.etPassengerName).requestFocus()
        }

        binding.btnGeneratePdf.setOnClickListener {
            val data = readForm()
            if (data.pnr.isBlank() || data.passengers.none { it.fullName.isNotBlank() }) {
                Toast.makeText(this, "يرجى إدخال رقم الحجز (PNR) واسم مسافر واحد على الأقل", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            TicketData.saveFixed(this, data)

            val safePnr = data.pnr.trim().replace(Regex("[^A-Za-z0-9_-]"), "_")
            val outDir = File(cacheDir, "tickets")
            val outFile = File(outDir, "MK_Flights_${safePnr}.pdf")

            try {
                TicketPdfGenerator.generate(data, outFile)
                val intent = Intent(this, PdfPreviewActivity::class.java).apply {
                    putExtra(PdfPreviewActivity.EXTRA_PDF_PATH, outFile.absolutePath)
                    putExtra(PdfPreviewActivity.EXTRA_PNR, safePnr)
                }
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "خطأ أثناء إنشاء PDF: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun populateForm(data: TicketData) {
        binding.etPnr.setText(data.pnr)
        binding.etFareClass.setText(data.fareClass)
        binding.etFlightPrefix.setText(data.flightPrefix)
        binding.etFlightDate.setText(data.flightDate)
        binding.etAirlineFlight.setText(data.airlineFlight)

        binding.etOriginCode.setText(data.originCode)
        binding.etDestinationCode.setText(data.destinationCode)
        binding.etOriginCity.setText(data.originCity)
        binding.etDestinationCity.setText(data.destinationCity)
        binding.etDepartureTime.setText(data.departureTime)
        binding.etArrivalTime.setText(data.arrivalTime)
        binding.etDuration.setText(data.duration)
        binding.etStopType.setText(data.stopType)

        binding.passengersContainer.removeAllViews()
        val initialPassengers = data.passengers.ifEmpty {
            listOf(PassengerEntry(data.fullName, data.passportNumber))
        }
        initialPassengers.forEach { p ->
            addPassengerRow(p.fullName, p.passportNumber)
        }
        binding.etETicket.setText(data.eTicketNumber)
        binding.etBookingDate.setText(data.bookingDate)
        binding.etPinCode.setText(data.pinCode)
        binding.etBaggage.setText(data.baggageAllowance)

        binding.etNoticeAirport.setText(data.noticeAirport)
        binding.etNoticeHours.setText(data.noticeHours)
        binding.etNoticeTime.setText(data.noticeTime)

        populateFixedFields(data)
    }

    private fun populateFixedFields(data: TicketData) {
        binding.etLogoTop.setText(data.logoTopText)
        binding.etLogoBottom.setText(data.logoBottomText)
        binding.etBrandTitle.setText(data.brandTitle)
        binding.etBrandSubtitle.setText(data.brandSubtitle)
        binding.etPnrLabel.setText(data.pnrBoxLabel)
        binding.etSectionItinerary.setText(data.sectionItineraryTitle)
        binding.etSectionPassenger.setText(data.sectionPassengerTitle)
        binding.etNoticePrefix.setText(data.noticePrefix)
        binding.etFooterPrefix.setText(data.footerBrandPrefix)
    }

    private fun clearVariableFields() {
        binding.etPnr.setText("")
        binding.etFareClass.setText("")
        binding.etFlightDate.setText("")
        binding.etAirlineFlight.setText("")
        binding.etOriginCode.setText("")
        binding.etDestinationCode.setText("")
        binding.etOriginCity.setText("")
        binding.etDestinationCity.setText("")
        binding.etDepartureTime.setText("")
        binding.etArrivalTime.setText("")
        binding.etDuration.setText("")
        binding.passengersContainer.removeAllViews()
        addPassengerRow("", "")
        binding.etETicket.setText("")
        binding.etBookingDate.setText("")
        binding.etPinCode.setText("")
        binding.etBaggage.setText("")
        binding.etNoticeAirport.setText("")
        binding.etNoticeTime.setText("")
    }

    private fun addPassengerRow(name: String, passport: String): View {
        val row = LayoutInflater.from(this).inflate(
            R.layout.item_passenger,
            binding.passengersContainer,
            false
        )
        val etName = row.findViewById<EditText>(R.id.etPassengerName)
        val etPassport = row.findViewById<EditText>(R.id.etPassengerPassport)
        val btnRemove = row.findViewById<MaterialButton>(R.id.btnRemovePassenger)

        etName.setText(name)
        etPassport.setText(passport)
        etName.setSelectAllOnFocus(true)
        etPassport.setSelectAllOnFocus(true)

        btnRemove.setOnClickListener {
            binding.passengersContainer.removeView(row)
            refreshPassengerIndices()
        }

        binding.passengersContainer.addView(row)
        refreshPassengerIndices()
        return row
    }

    private fun refreshPassengerIndices() {
        val count = binding.passengersContainer.childCount
        for (i in 0 until count) {
            val row = binding.passengersContainer.getChildAt(i)
            row.findViewById<TextView>(R.id.tvPassengerIndex).text = "مسافر ${i + 1}"
            row.findViewById<MaterialButton>(R.id.btnRemovePassenger).visibility =
                if (count > 1) View.VISIBLE else View.GONE
        }
    }

    private fun readPassengers(): List<PassengerEntry> {
        val list = mutableListOf<PassengerEntry>()
        for (i in 0 until binding.passengersContainer.childCount) {
            val row = binding.passengersContainer.getChildAt(i)
            val name = row.findViewById<EditText>(R.id.etPassengerName).text?.toString().orEmpty().trim()
            val passport = row.findViewById<EditText>(R.id.etPassengerPassport).text?.toString().orEmpty().trim()
            if (name.isNotEmpty() || passport.isNotEmpty()) {
                list.add(PassengerEntry(name, passport))
            }
        }
        return list
    }

    private fun readForm(): TicketData {
        val defaults = TicketData.loadFixedInto(this, TicketData())
        val passengerList = readPassengers()
        val firstPassenger = passengerList.firstOrNull()
        return defaults.copy(
            pnr = binding.etPnr.text?.toString().orEmpty(),
            fareClass = binding.etFareClass.text?.toString().orEmpty(),
            flightPrefix = binding.etFlightPrefix.text?.toString().orEmpty(),
            flightDate = binding.etFlightDate.text?.toString().orEmpty(),
            airlineFlight = binding.etAirlineFlight.text?.toString().orEmpty(),
            originCode = binding.etOriginCode.text?.toString().orEmpty(),
            destinationCode = binding.etDestinationCode.text?.toString().orEmpty(),
            originCity = binding.etOriginCity.text?.toString().orEmpty(),
            destinationCity = binding.etDestinationCity.text?.toString().orEmpty(),
            departureTime = binding.etDepartureTime.text?.toString().orEmpty(),
            arrivalTime = binding.etArrivalTime.text?.toString().orEmpty(),
            duration = binding.etDuration.text?.toString().orEmpty(),
            stopType = binding.etStopType.text?.toString().orEmpty(),
            fullName = firstPassenger?.fullName.orEmpty(),
            passportNumber = firstPassenger?.passportNumber.orEmpty(),
            passengers = passengerList,
            eTicketNumber = binding.etETicket.text?.toString().orEmpty(),
            bookingDate = binding.etBookingDate.text?.toString().orEmpty(),
            pinCode = binding.etPinCode.text?.toString().orEmpty(),
            baggageAllowance = binding.etBaggage.text?.toString().orEmpty(),
            noticeAirport = binding.etNoticeAirport.text?.toString().orEmpty(),
            noticeHours = binding.etNoticeHours.text?.toString().orEmpty().ifBlank { "3" },
            noticeTime = binding.etNoticeTime.text?.toString().orEmpty(),
            logoTopText = binding.etLogoTop.text?.toString().orEmpty().ifBlank { defaults.logoTopText },
            logoBottomText = binding.etLogoBottom.text?.toString().orEmpty().ifBlank { defaults.logoBottomText },
            brandTitle = binding.etBrandTitle.text?.toString().orEmpty().ifBlank { defaults.brandTitle },
            brandSubtitle = binding.etBrandSubtitle.text?.toString().orEmpty().ifBlank { defaults.brandSubtitle },
            pnrBoxLabel = binding.etPnrLabel.text?.toString().orEmpty().ifBlank { defaults.pnrBoxLabel },
            sectionItineraryTitle = binding.etSectionItinerary.text?.toString().orEmpty().ifBlank { defaults.sectionItineraryTitle },
            sectionPassengerTitle = binding.etSectionPassenger.text?.toString().orEmpty().ifBlank { defaults.sectionPassengerTitle },
            noticePrefix = binding.etNoticePrefix.text?.toString().orEmpty().ifBlank { defaults.noticePrefix },
            footerBrandPrefix = binding.etFooterPrefix.text?.toString().orEmpty().ifBlank { defaults.footerBrandPrefix }
        )
    }
}
