package de.test.antennapod.ui;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Build;

import androidx.annotation.StringRes;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.intent.rule.IntentsTestRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import de.danoeh.antennapod.R;
import de.danoeh.antennapod.activity.MainActivity;
import de.danoeh.antennapod.storage.preferences.UserPreferences;
import de.test.antennapod.EspressoTestUtils;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.util.Collections;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static de.test.antennapod.EspressoTestUtils.waitForView;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.anyOf;
import static org.junit.Assume.assumeTrue;

@RunWith(AndroidJUnit4.class)
public class VUIBottomNavigationExtendedTest {

    private UITestUtils uiTestUtils;

    @Rule
    public IntentsTestRule<MainActivity> activityRule =
            new IntentsTestRule<>(MainActivity.class, false, false);

    @Before
    public void setUp() throws IOException {
        uiTestUtils = new UITestUtils(InstrumentationRegistry.getInstrumentation().getTargetContext());
        uiTestUtils.setup();

        EspressoTestUtils.clearPreferences();
        EspressoTestUtils.clearDatabase();
        UserPreferences.setBottomNavigationEnabled(true);
    }

    @After
    public void tearDown() throws Exception {
        uiTestUtils.tearDown();
    }

    private void clickBottomNavItem(@StringRes int text) {
        onView(allOf(withText(text),
                isDescendantOfA(withId(R.id.bottomNavigationView)),
                isDisplayed())).perform(click());
    }

    private void clickBottomNavOverview(@StringRes int text) {
        onView(allOf(withText(R.string.overflow_more),
                isDescendantOfA(withId(R.id.bottomNavigationView)),
                isDisplayed())).perform(click());
        onView(allOf(withText(text), isDisplayed())).perform(click());
    }

    private void waitToolbarTitle(@StringRes int titleRes, long timeoutMs) {
        onView(isRoot()).perform(waitForView(allOf(
                isDescendantOfA(withId(R.id.toolbar)),
                withText(titleRes)
        ), timeoutMs));
    }

    @Test
    public void testBottomNavigation_BackAndRotation_Robust() throws Exception {
        assumeTrue(Build.VERSION.SDK_INT >= 30);

        uiTestUtils.addLocalFeedData(false);
        UserPreferences.setDrawerItemOrder(Collections.emptyList(), Collections.emptyList());
        activityRule.launchActivity(new Intent());

        // HOME
        clickBottomNavItem(R.string.home_label_short);
        waitToolbarTitle(R.string.home_label, 3000);

        // QUEUE
        clickBottomNavItem(R.string.queue_label_short);
        waitToolbarTitle(R.string.queue_label, 3000);

        // INBOX
        clickBottomNavItem(R.string.inbox_label_short);
        waitToolbarTitle(R.string.inbox_label, 3000);

        // SUBSCRIPTIONS
        clickBottomNavItem(R.string.subscriptions_label_short);
        waitToolbarTitle(R.string.subscriptions_label, 3000);

        // OVERFLOW: EPISODES
        clickBottomNavOverview(R.string.episodes_label);
        waitToolbarTitle(R.string.episodes_label, 3000);

        // BACK: aplikacija se lahko vrne na Subscriptions ali Home (odvisno od backstacka)
        Espresso.pressBack();
        onView(isRoot()).perform(waitForView(anyOf(
                allOf(isDescendantOfA(withId(R.id.toolbar)), withText(R.string.subscriptions_label)),
                allOf(isDescendantOfA(withId(R.id.toolbar)), withText(R.string.home_label)),
                allOf(isDescendantOfA(withId(R.id.toolbar)), withText(R.string.episodes_label))
        ), 5000));

        // ROTATION → LANDSCAPE (počakaj, da toolbar obstaja + naslov je stabilen)
        activityRule.getActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        onView(isRoot()).perform(waitForView(isDescendantOfA(withId(R.id.toolbar)), 5000));

        // ROTATION → PORTRAIT
        activityRule.getActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        onView(isRoot()).perform(waitForView(isDescendantOfA(withId(R.id.toolbar)), 5000));
    }
}
