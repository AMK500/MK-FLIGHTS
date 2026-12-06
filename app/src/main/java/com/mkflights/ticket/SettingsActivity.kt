package com.mkflights.ticket

import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.mkflights.ticket.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private var availableRelease: AppUpdater.ReleaseInfo? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyInsets()

        binding.tvCurrentVersion.text = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"
        binding.tvRepoInfo.text =
            "مستودع التحديثات: ${AppUpdater.GITHUB_OWNER}/${AppUpdater.GITHUB_REPO}\nمحرك الطباعة: A4 Vector PDF (595 × 842 pt)"

        binding.btnSettingsBack.setOnClickListener { finish() }

        binding.btnUpdateAction.setOnClickListener {
            val release = availableRelease
            if (release != null) {
                AppUpdater.downloadAndInstallApk(this, release)
            } else {
                checkUpdates()
            }
        }

        binding.btnResetTemplateSettings.setOnClickListener {
            TicketData.resetFixed(this)
            Toast.makeText(this, "تمت استعادة التفاصيل الثابتة الافتراضية", Toast.LENGTH_SHORT).show()
        }

        checkUpdates()
    }

    private fun applyInsets() {
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false
        val topBase = binding.settingsTopBar.paddingTop
        val scrollBaseBottom = binding.settingsScroll.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            binding.settingsTopBar.updatePadding(top = topBase + bars.top)
            binding.settingsScroll.updatePadding(bottom = scrollBaseBottom + bars.bottom)
            insets
        }
    }

    private fun checkUpdates() {
        availableRelease = null
        binding.tvUpdateBadge.text = "جاري الفحص..."
        binding.tvUpdateBadge.setBackgroundColor(Color.parseColor("#EFF6FF"))
        binding.tvUpdateBadge.setTextColor(Color.parseColor("#2563EB"))
        binding.tvLatestVersion.text = "..."
        binding.btnUpdateAction.isEnabled = false
        binding.btnUpdateAction.text = "جاري الفحص..."

        AppUpdater.fetchLatestRelease { result ->
            if (isFinishing || isDestroyed) return@fetchLatestRelease
            binding.btnUpdateAction.isEnabled = true

            when (result) {
                is AppUpdater.CheckResult.UpdateAvailable -> {
                    availableRelease = result.release
                    binding.tvUpdateBadge.text = "تحديث جديد متاح!"
                    binding.tvUpdateBadge.setBackgroundColor(Color.parseColor("#FEF2F2"))
                    binding.tvUpdateBadge.setTextColor(Color.parseColor("#C41E22"))
                    binding.tvLatestVersion.text = "v${result.release.versionName}"
                    binding.tvReleaseNotes.text = result.release.releaseNotes
                    binding.btnUpdateAction.text = "تحميل وتثبيت التحديث v${result.release.versionName}"
                    binding.btnUpdateAction.setBackgroundColor(Color.parseColor("#C41E22"))
                }
                is AppUpdater.CheckResult.UpToDate -> {
                    binding.tvUpdateBadge.text = "أنت على أحدث إصدار ✓"
                    binding.tvUpdateBadge.setBackgroundColor(Color.parseColor("#ECFDF5"))
                    binding.tvUpdateBadge.setTextColor(Color.parseColor("#059669"))
                    binding.tvLatestVersion.text = "v${result.latestVersion}"
                    binding.tvReleaseNotes.text = result.releaseNotes
                    binding.btnUpdateAction.text = "فحص التحديثات مرة أخرى"
                    binding.btnUpdateAction.setBackgroundColor(Color.parseColor("#0F172A"))
                }
                is AppUpdater.CheckResult.NoReleasesYet -> {
                    binding.tvUpdateBadge.text = "أنت على أحدث إصدار ✓"
                    binding.tvUpdateBadge.setBackgroundColor(Color.parseColor("#ECFDF5"))
                    binding.tvUpdateBadge.setTextColor(Color.parseColor("#059669"))
                    binding.tvLatestVersion.text = "v${BuildConfig.VERSION_NAME}"
                    binding.tvReleaseNotes.text = result.message
                    binding.btnUpdateAction.text = "فحص التحديثات مرة أخرى"
                    binding.btnUpdateAction.setBackgroundColor(Color.parseColor("#0F172A"))
                }
                is AppUpdater.CheckResult.Error -> {
                    binding.tvUpdateBadge.text = "تعذر الاتصال"
                    binding.tvUpdateBadge.setBackgroundColor(Color.parseColor("#FEF3C7"))
                    binding.tvUpdateBadge.setTextColor(Color.parseColor("#B45309"))
                    binding.tvLatestVersion.text = "غير متاح"
                    binding.tvReleaseNotes.text = result.message
                    binding.btnUpdateAction.text = "إعادة المحاولة"
                    binding.btnUpdateAction.setBackgroundColor(Color.parseColor("#0F172A"))
                }
            }
        }
    }
}
