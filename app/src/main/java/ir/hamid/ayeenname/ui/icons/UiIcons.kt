package ir.hamid.ayeenname.ui.icons

import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import ir.hamid.ayeenname.R

/** Uicons Regular Rounded vectors adopted from the reference Android project. */
object UiIcons {
    val Home = R.drawable.uicon_home
    val HomeFilled = R.drawable.uicon_home_filled
    val Book = R.drawable.uicon_book_open
    val BookFilled = R.drawable.uicon_book_open_filled
    val Quiz = R.drawable.uicon_quiz
    val QuizFilled = R.drawable.uicon_quiz_filled
    val Settings = R.drawable.uicon_settings
    val Gear = R.drawable.uicon_gear
    val Review = R.drawable.uicon_review
    val ReviewFilled = R.drawable.uicon_review_filled
    val Bookmark = R.drawable.uicon_bookmark
    val BookmarkFilled = R.drawable.uicon_bookmark_filled
    val Star = R.drawable.uicon_star
    val StarFilled = R.drawable.uicon_star_filled
    val Crown = R.drawable.uicon_crown
    val CrownFilled = R.drawable.uicon_crown_filled
    val SparklesFilled = R.drawable.uicon_sparkles_filled
    val PlanetFilled = R.drawable.uicon_planet_filled
    val MusicNoteFilled = R.drawable.uicon_music_note_filled
    val SpeakerFilled = R.drawable.uicon_speaker_filled
    val HeartFilled = R.drawable.uicon_heart_filled
    val DarkFilled = R.drawable.uicon_dark_filled
    val Check = R.drawable.uicon_check
    val CheckFilled = R.drawable.uicon_check_filled
    val Cross = R.drawable.uicon_cross
    val ChevronForward = R.drawable.uicon_chevron_forward
    val Back = R.drawable.uicon_back
    val Dark = R.drawable.uicon_dark
    val Light = R.drawable.uicon_light
    val LightFilled = R.drawable.uicon_light_filled
    val Flag = R.drawable.uicon_flag
    val Eye = R.drawable.uicon_eye
    val EyeClosed = R.drawable.uicon_eye_closed
    val Chalkboard = R.drawable.uicon_chalkboard
    val ChalkboardFilled = R.drawable.uicon_chalkboard_filled
}

@Composable
fun AppIcon(
    icon: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    Icon(painter = painterResource(icon), contentDescription = contentDescription, modifier = modifier, tint = tint)
}
