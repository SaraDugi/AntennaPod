package de.test.antennapod.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;

import androidx.preference.PreferenceManager;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;
import androidx.test.rule.ActivityTestRule;

import de.danoeh.antennapod.R;
import de.danoeh.antennapod.storage.preferences.UserPreferences;
import de.danoeh.antennapod.ui.screen.preferences.PreferenceActivity;
import de.test.antennapod.EspressoTestUtils;

import org.awaitility.Awaitility;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.TimeUnit;

import static de.test.antennapod.EspressoTestUtils.clickPreference;
import static org.junit.Assert.assertEquals;

@LargeTest
@RunWith(AndroidJUnit4.class)
public class VUIPersistentPlaybackControlsTest {

    private Resources res;

    @Rule
    public ActivityTestRule<PreferenceActivity> activityRule =
            new ActivityTestRule<>(PreferenceActivity.class, false, false);

    @Before
    public void setUp() {
        EspressoTestUtils.clearDatabase();
        EspressoTestUtils.clearPreferences();

        activityRule.launchActivity(new Intent());
        SharedPreferences prefs = PreferenceManager
                .getDefaultSharedPreferences(activityRule.getActivity());
        // globalne nastavite za autodownload, če jih app zahteva
        prefs.edit().putBoolean(UserPreferences.PREF_AUTODL_GLOBAL, true).commit();

        res = activityRule.getActivity().getResources();
        UserPreferences.init(activityRule.getActivity());
    }

    @Test
    public void testTogglePersistentPlaybackControlsTwice() {
        // 1) Pojdi v razdelek "User interface"
        clickPreference(R.string.user_interface_label);

        final boolean originalValue = UserPreferences.isPersistNotify();

        // 2) Vklopi/izklopi – prvi klik
        clickPreference(R.string.pref_persistNotify_title);
        Awaitility.await().atMost(1000, TimeUnit.MILLISECONDS)
                .until(() -> UserPreferences.isPersistNotify() != originalValue);

        boolean toggledValue = UserPreferences.isPersistNotify();

        // 3) Drugi klik – nazaj na začetno stanje
        clickPreference(R.string.pref_persistNotify_title);
        Awaitility.await().atMost(1000, TimeUnit.MILLISECONDS)
                .until(() -> UserPreferences.isPersistNotify() == originalValue);

        // 4) Asserta – preveri, da smo se res vrnili na original
        assertEquals("First toggle should flip the value",
                !originalValue, toggledValue);
        assertEquals("Second toggle should restore the original value",
                originalValue, UserPreferences.isPersistNotify());
    }
}
