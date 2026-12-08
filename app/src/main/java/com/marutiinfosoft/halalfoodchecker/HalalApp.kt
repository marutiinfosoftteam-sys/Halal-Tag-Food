package com.marutiinfosoft.halalfoodchecker

import android.app.Application
import com.marutiinfosoft.halalfoodchecker.core.TipNotifications
import com.marutiinfosoft.halalfoodchecker.data.Prefs
import com.marutiinfosoft.halalfoodchecker.data.Repository

class HalalApp : Application() {
    lateinit var prefs: Prefs
        private set
    lateinit var repository: Repository
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        prefs = Prefs(this)
        repository = Repository(this, prefs)
        com.marutiinfosoft.halalfoodchecker.data.content.ContentLocalizer.init(this, com.marutiinfosoft.halalfoodchecker.core.LocaleHelper.current(prefs.language))
        TipNotifications.createChannel(com.marutiinfosoft.halalfoodchecker.core.LocaleHelper.wrap(this, prefs.language))
        TipNotifications.sync(this, prefs.tipNotifications.value)
    }

    companion object {
        lateinit var instance: HalalApp
            private set
    }
}
