package tw.asm.livewallpaper

import android.app.Activity
import android.app.WallpaperManager
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class SettingsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (24 * resources.displayMetrics.density).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
            setBackgroundColor(0xFF050607.toInt())
        }
        val title = TextView(this).apply {
            text = "ASM  /  LIVE SYSTEM MONITOR"
            textSize = 22f
            setTextColor(0xFFF4F6F8.toInt())
        }
        val desc = TextView(this).apply {
            text = "\nASM 0.4.0 使用非對稱自適應卡片。每張硬體資訊卡依資料量安排不同尺寸，不再平均分格。桌布在可見時定期更新。\n\n設定時若系統提供選項，請選擇「僅鎖定螢幕」。原生時鐘、通知與指紋解鎖區域會保留。\n\n注意：Android 權限限制下，GPU 使用率、每核心負載、CPU 溫度等資料可能無法讀取；無法取得的欄位會顯示 N/A。"
            textSize = 14f
            setTextColor(0xFF9AA6B2.toInt())
        }
        val button = Button(this).apply {
            text = "設定 ASM 動態桌布"
            setOnClickListener {
                val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                    putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                        android.content.ComponentName(this@SettingsActivity, AsmWallpaperService::class.java))
                }
                startActivity(intent)
            }
        }
        layout.addView(title)
        layout.addView(desc)
        layout.addView(button)
        setContentView(layout)
    }
}
