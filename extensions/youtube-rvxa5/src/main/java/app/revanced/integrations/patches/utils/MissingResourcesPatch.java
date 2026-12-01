package app.revanced.integrations.patches.utils;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.revanced.integrations.utils.LogHelper;
import app.revanced.integrations.utils.ResourceType;
import app.revanced.integrations.utils.ReVancedUtils;
import app.revanced.integrations.utils.ResourceUtils;

/**
 * Runtime part of the "Add missing resources" patch (YouTube 16.40.36).
 * <p>
 * Newer servers (the app spoofs a 20.x client) send icon types and resources that 16.40.36 does not know.
 * {@link #getLegacyIconType(int)} maps the new "Cairo" icon type numbers to the legacy icon types with the same meaning,
 * the drawable helpers only make sure that an unknown icon (resource id 0) never crashes the app.
 */
@SuppressWarnings("unused")
public final class MissingResourcesPatch {

    private MissingResourcesPatch() {
    }

    /**
     * Called at the start of the icon type enum lookup (proto number -> enum).
     * Every target value below exists in the icon type enum of 16.40.36 and has a drawable there.
     * <p>
     * Why: for an unknown number the lookup returns null -> UNKNOWN -> drawable id 0, which showed the wrong icon
     * (or none). Servers of newer versions (20.x / 21.x) send the "Cairo" icon types (numbers 1144..1233) and a few new
     * types that stand for the same picture as an icon that 16.40.36 already has.
     * <p>
     * The table was made by comparing the icon type enums and the icon -> drawable tables of 16.40.36, 20.05.46 and
     * 21.07.240 (the numbers are the same in all of them): a number is mapped when the old app has an icon type with the
     * same meaning AND a drawable for it. The first group (the bar at the bottom, search, bell, create, settings) is
     * confirmed by the drawables of the newer versions (for example TAB_HOME_CAIRO uses yt_outline_home_cairo_black_24).
     * Entries marked "closest icon" have no exact equivalent in 16.40.36, the nearest old picture is used instead.
     * <p>
     * Not mapped (16.40.36 has no picture for them, they stay as before): YOUTUBE_LOGO_CAIRO_PLACEHOLDER_DARK,
     * YOUTUBE_PREMIUM_LOGO_CAIRO_PLACEHOLDER_DARK (the old app has only the light wordmark in its icon table),
     * FASHION_LOGO_CAIRO, GAMING_LOGO_CAIRO, PLAYABLES_LOGO_CAIRO, TROPHY_CAIRO.
     *
     * @param iconType icon type number sent by the server.
     * @return the icon type number to use.
     */
    public static int getLegacyIconType(int iconType) {
        switch (iconType) {
            case 964:
                return 835; // BROADCAST -> OUTLINE_RADAR_LIVE (closest icon)
            case 1021:
                return 345; // CLAPPERBOARD -> MOVIES (closest icon)
            case 1144:
                return 158; // YOUTUBE_LOGO_CAIRO_PLACEHOLDER -> YOUTUBE_LOGO
            case 1146:
                return 531; // YOUTUBE_PREMIUM_LOGO_CAIRO_PLACEHOLDER -> YOUTUBE_PREMIUM_LOGO_SHORT
            case 1149:
                return 600; // SEARCH_TAB_LARGE -> SEARCH_LARGE
            case 1150:
                return 741; // PREMIUM_STANDALONE_CAIRO -> PREMIUM_STANDALONE
            case 1154:
                return 406; // TAB_HOME_CAIRO -> PIVOT_HOME
            case 1155:
                return 408; // TAB_SUBSCRIPTIONS_CAIRO -> PIVOT_SUBSCRIPTIONS
            case 1156:
                return 355; // TAB_ACTIVITY_CAIRO -> TAB_ACTIVITY
            case 1157:
                return 776; // TAB_SHORTS_CAIRO -> TAB_SHORTS
            case 1158:
                return 239; // ACCOUNT_CIRCLE_CAIRO -> ACCOUNT_CIRCLE
            case 1159:
                return 504; // INCOGNITO_CAIRO -> INCOGNITO_CIRCLE
            case 1160:
                return 60; // SEARCH_CAIRO -> SEARCH
            case 1161:
                return 734; // CREATION_TAB_LARGE_CAIRO -> CREATION_TAB_LARGE
            case 1162:
                return 44; // SETTINGS_CAIRO -> SETTINGS
            case 1174:
                return 48; // SHARE_CAIRO -> SHARE
            case 1183:
                return 2; // WATCH_HISTORY_CAIRO -> WATCH_HISTORY
            case 1184:
                return 789; // SHOPPING_BAG_CAIRO -> SHOPPING_BAG
            case 1185:
                return 264; // NOTIFICATIONS_CAIRO -> NOTIFICATIONS
            case 1186:
                return 46; // BOOKMARK_CAIRO -> ADD_TO_PLAYLIST (closest icon)
            case 1187:
                return 19; // EXPAND_CAIRO -> EXPAND
            case 1188:
                return 221; // CHEVRON_RIGHT_CAIRO -> CHEVRON_RIGHT
            case 1189:
                return 20; // COLLAPSE_CAIRO -> COLLAPSE
            case 1190:
                return 345; // CLAPPERBOARD_CAIRO -> MOVIES (closest icon)
            case 1191:
                return 3; // WATCH_LATER_CAIRO -> WATCH_LATER
            case 1192:
                return 147; // OFFLINE_DOWNLOAD_CAIRO -> OFFLINE_DOWNLOAD
            case 1194:
                return 201; // TRENDING_CAIRO -> TRENDING
            case 1195:
                return 52; // FLAG_CAIRO -> FLAG
            case 1197:
                return 7; // PLAYLISTS_CAIRO -> PLAYLISTS
            case 1198:
                return 185; // VIEW_LIST_CAIRO -> VIEW_LIST
            case 1199:
                return 98; // FEEDBACK_CAIRO -> FEEDBACK
            case 1200:
                return 658; // MY_VIDEOS_CAIRO -> MY_VIDEOS
            case 1201:
                return 549; // NEWS_CAIRO -> BREAKING_NEWS (closest icon)
            case 1202:
                return 835; // BROADCAST_CAIRO -> OUTLINE_RADAR_LIVE (closest icon)
            case 1203:
                return 80; // HELP_CAIRO -> HELP
            case 1204:
                return 102; // LIVE_CAIRO -> LIVE
            case 1205:
                return 576; // CONTENT_CUT_CAIRO -> CONTENT_CUT
            case 1206:
                return 16; // LIKES_PLAYLIST_CAIRO -> LIKES_PLAYLIST
            case 1209:
                return 784; // YOUTUBE_MUSIC_MONOCHROME_CAIRO -> YOUTUBE_MUSIC_MONOCHROME
            case 1210:
                return 587; // COURSE_CAIRO -> COURSE
            case 1211:
                return 21; // MUSIC_CAIRO -> MUSIC
            case 1214:
                return 258; // ACCOUNT_BOX_CAIRO -> ACCOUNT_BOX
            case 1232:
                return 587; // LEARNING -> COURSE (closest icon)
            case 1233:
                return 587; // LEARNING_CAIRO -> COURSE (closest icon)
            default:
                return iconType;
        }
    }

    /**
     * Context.getDrawable(id) for the case that id is 0 (icon unknown to this app version).
     */
    public static Drawable getDrawable(Context context, int id) {
        if (id != 0 && context != null) {
            try {
                return context.getDrawable(id);
            } catch (Resources.NotFoundException ex) {
                LogHelper.printException(MissingResourcesPatch.class, "Missing drawable id: " + id, ex);
            }
        }

        return transparent();
    }

    /**
     * Resources.getDrawable(id, theme) for the case that id is 0 (icon unknown to this app version).
     */
    public static Drawable getDrawable(Resources resources, int id, Resources.Theme theme) {
        if (id != 0 && resources != null) {
            try {
                return resources.getDrawable(id, theme);
            } catch (Resources.NotFoundException ex) {
                LogHelper.printException(MissingResourcesPatch.class, "Missing drawable id: " + id, ex);
            }
        }

        return transparent();
    }

    private static Drawable transparent() {
        return new ColorDrawable(Color.TRANSPARENT);
    }

    // region Icons of the comment buttons (like / dislike)

    /** Tint of the icon of a comment button when the color attribute of the theme cannot be read (light theme). */
    private static final int COMMENT_ICON_LIGHT_THEME_COLOR = 0xFF606060;

    /**
     * Replaces the method of the comment toolbar that paints the icon of the like / dislike button (drawable id + theme attribute
     * of the color).
     * <p>
     * Why: below each comment the app puts a picture (thumb up / down, from its own resources) and paints it with the color of
     * the theme. With the answers of the spoofed 20.x client the pictures were there (the numbers are placed after them) but
     * invisible, on the light and on the dark theme. The original method paints the drawable that
     * {@code Context.getDrawable} returns as it is: such drawables share one state (including the tint) with every other
     * place that shows the same picture, so a transparent tint set once (color not found) made all of them invisible, and a
     * color that could not be read became 0 = transparent. Here the drawable is made independent first (mutate) and a color that
     * cannot be read or is transparent is replaced by white (dark theme) or dark gray (light theme).
     *
     * @param context   Android context of the button (carries the theme).
     * @param drawable  resource id of the picture.
     * @param attribute attribute of the theme that holds the color of the picture.
     * @return the painted picture, null when it cannot be loaded.
     */
    public static Drawable getCommentIcon(Context context, int drawable, int attribute) {
        try {
            Drawable icon = getDrawable(context, drawable);
            if (icon == null) return null;

            icon = icon.mutate();
            int tint = getIconTint(context, attribute);
            icon.setTint(tint);
            diagCommentIcon(context, drawable, attribute, tint, icon); // DIAG
            return icon;
        } catch (Exception ex) {
            LogHelper.printException(MissingResourcesPatch.class, "Failed to load the icon of a comment button: " + drawable, ex);
            return null;
        }
    }

    private static int getIconTint(Context context, int attribute) {
        Resources.Theme theme = context.getTheme();

        if (attribute != 0 && theme != null) {
            TypedArray array = theme.obtainStyledAttributes(new int[]{attribute});
            try {
                ColorStateList color = array.getColorStateList(0);
                if (color != null && Color.alpha(color.getDefaultColor()) != 0) {
                    return color.getDefaultColor();
                }
            } finally {
                array.recycle();
            }
        }

        LogHelper.printException(MissingResourcesPatch.class, "Color of a comment icon not found, attribute id: " + attribute);

        return getDarkTextColor(context) != null ? Color.WHITE : COMMENT_ICON_LIGHT_THEME_COLOR;
    }

    // endregion

    // region Default color of the Litho text (dark theme)

    /**
     * Result of the last theme lookup: the text color of one theme (null = the theme is not dark, keep the original color).
     */
    private static final class TextColorOfTheme {
        final WeakReference<Resources.Theme> theme;
        final ColorStateList darkColor;

        TextColorOfTheme(Resources.Theme theme, ColorStateList darkColor) {
            this.theme = new WeakReference<>(theme);
            this.darkColor = darkColor;
        }
    }

    private static volatile TextColorOfTheme lastTextColor;

    /**
     * Called at the start of the three methods that measure / draw a Litho text (the default color list is a parameter of each).
     * <p>
     * Why: the text component of the feed (video title, channel line, shelf titles ...) paints every part of the text that
     * has no color of its own with a fixed default color, which is black. The text of the feed that this old app gets
     * from a current server carries no color (the server relies on the theme), so on the dark theme it was black on a dark
     * background (and the rest of the app, which reads the colors of the theme, was white).
     * <p>
     * The default color is replaced by the primary text color of the theme the text is shown in (the attribute that every
     * native text of the app uses), only when that color is light, which means a dark theme. On the light theme
     * null is returned and the original color stays, so nothing changes there. Text that has a color of its own (links, badges, the
     * labels on the thumbnails) is not affected, because its color is applied by a span over the default one.
     *
     * @param context Android context of the component (carries the theme).
     * @return the color list to paint with on a dark theme, or null to keep the original color list.
     */
    public static ColorStateList getDarkTextColor(Context context) {
        if (context == null) return null;

        try {
            Resources.Theme theme = context.getTheme();
            if (theme == null) return null;

            TextColorOfTheme last = lastTextColor;
            if (last == null || last.theme.get() != theme) {
                last = new TextColorOfTheme(theme, resolveDarkThemeTextColor(context, theme));
                lastTextColor = last;
            }

            return last.darkColor;
        } catch (Exception ex) {
            LogHelper.printException(MissingResourcesPatch.class, "Failed to read the text color of the theme", ex);
            return null;
        }
    }

    /**
     * @return the primary text color of the theme when the theme is dark (that color is light), otherwise null.
     */
    private static ColorStateList resolveDarkThemeTextColor(Context context, Resources.Theme theme) {
        int attribute = ResourceUtils.identifier("ytTextPrimary", ResourceType.ATTR, context);
        if (attribute == 0) return null;

        TypedArray array = theme.obtainStyledAttributes(new int[]{attribute});
        try {
            ColorStateList color = array.getColorStateList(0);
            if (color == null) return null;

            int rgb = color.getDefaultColor();
            // Perceived brightness (0..255) of the color: light text means a dark theme.
            int brightness = (Color.red(rgb) * 299 + Color.green(rgb) * 587 + Color.blue(rgb) * 114) / 1000;
            return brightness > 160 ? color : null;
        } finally {
            array.recycle();
        }
    }

    /** Largest channel value of a color that is still "almost black" (0x59 = 89 of 255): black, #0F0F0F, the dark browns ... */
    private static final int ALMOST_BLACK_MAX_CHANNEL = 0x59;

    /**
     * Called for every part of a text (a "run") that the server paints with its own color, before the color span is created.
     * <p>
     * Why: the server of the posts / the description of the video sends the colors of the light theme (text #0F0F0F, dark browns
     * on the tinted description panel) and this old app has no other color to use, so on the dark theme that text was almost
     * black on a dark background. On a dark theme an almost black run color is replaced by the primary text color of the theme
     * (the alpha of the original color is kept). Every other color (links, red badges, grays ...) and the light theme are
     * not touched.
     *
     * @param color   ARGB color of the run.
     * @param context Android context of the text component (carries the theme).
     * @return the color to paint the run with.
     */
    public static int adjustTextRunColor(int color, Context context) {
        try {
            int max = Math.max(Color.red(color), Math.max(Color.green(color), Color.blue(color)));
            if (max > ALMOST_BLACK_MAX_CHANNEL) return color;

            ColorStateList primary = getDarkTextColor(context);
            if (primary == null) return color;

            return (color & 0xFF000000) | (primary.getDefaultColor() & 0x00FFFFFF);
        } catch (Exception ex) {
            LogHelper.printException(MissingResourcesPatch.class, "Failed to adjust the color of a text run", ex);
            return color;
        }
    }

    // endregion

    // region Icons by name (dark theme + names that only newer apps know)

    private static final String BLACK_MARK = "_black_";
    private static final String WHITE_MARK = "_white_";

    /** An icon that was found for a name: its resource id and name, and whether it stands in for another name. */
    private static final class IconByName {
        final int id;
        final String name;
        final boolean substitute;

        IconByName(int id, String name, boolean substitute) {
            this.id = id;
            this.name = name;
            this.substitute = substitute;
        }
    }

    private static final IconByName NO_ICON = new IconByName(0, "", false);

    /** Result of the lookup of a drawable name (resource ids never change while the app runs). */
    private static final Map<String, IconByName> iconsByName = new ConcurrentHashMap<>();

    /** Resource id of the white variant of a drawable name, or 0 when there is none. */
    private static final Map<String, Integer> whiteIconIds = new ConcurrentHashMap<>();

    /**
     * Name of an icon of the app: yt_{outline|fill}_{picture}[_cairo|_experimental]_{black|white}_{size}.
     * Groups: 1 = style, 2 = picture, 3 = color, 4 = size.
     */
    private static final Pattern ICON_NAME = Pattern.compile(
            "^yt_(outline|fill|filled)_(?:experimental_)?(.+?)(?:_(?:cairo|experimental|v\\d{1,2}))*_(black|white)_(\\d{1,3})$");

    /** Sizes that are tried when the size that was asked for does not exist (all drawables are scaled by the view anyway). */
    private static final int[] FALLBACK_SIZES = {24, 18, 16, 20};

    /**
     * The same picture under another name: names that newer apps use -> names that 16.40.36 has.
     * (picture name of the server, picture name of this app)
     */
    private static final String[][] PICTURE_ALIASES = {
            {"thumbs_up", "thumb_up"},
            {"thumbs_down", "thumb_down"},
            {"like", "thumb_up"},
            {"dislike", "thumb_down"},
            {"comment", "message_bubble_right"},
            {"comments", "message_bubble_right"},
            {"reply", "message_bubble_right"},
            {"chat_bubble", "message_bubble_right"},
            {"chat", "message_bubble_right"},
            {"message", "message_bubble_right"},
            {"more_vert", "overflow_vertical"},
            {"more_vertical", "overflow_vertical"},
            {"more_horiz", "overflow_horizontal"},
            {"more_horizontal", "overflow_horizontal"},
            {"delete", "trash_can"},
            {"trash", "trash_can"},
            {"edit", "pencil"},
            {"close", "x_mark"},
            {"cancel", "x_mark"},
            {"clear", "x_mark"},
            {"favorite", "heart"},
            {"notifications", "bell"},
            {"notification", "bell"},
            {"playlist_add", "list_add"},
            {"watch_later", "clock"},
            {"history", "clock"},
            {"info", "info_circle"},
            {"help", "question_circle"},
            {"settings", "gear"},
    };

    /**
     * Finds an icon for a drawable name: the icon itself, or when the app has no icon with that name the icon of the same
     * picture under the name that 16.40.36 uses (without "_cairo", another size, a different spelling of the picture).
     */
    private static IconByName findIcon(Context context, String name) {
        IconByName found = iconsByName.get(name);
        if (found != null) return found;

        int id = ResourceUtils.identifier(name, ResourceType.DRAWABLE, context);
        if (id != 0) {
            found = new IconByName(id, name, false);
        } else {
            found = findSubstitute(context, name);
        }

        iconsByName.put(name, found);
        return found;
    }

    private static IconByName findSubstitute(Context context, String name) {
        Matcher matcher = ICON_NAME.matcher(name);
        if (!matcher.matches()) return NO_ICON;

        String style = matcher.group(1);
        if (style.equals("filled")) style = "fill";
        String picture = matcher.group(2);
        String color = matcher.group(3);
        int size = Integer.parseInt(matcher.group(4));

        String[] pictures = {picture, aliasOf(picture)};
        // "fill" icons that this app does not have fall back to the outlined picture.
        String[] styles = style.equals("fill") ? new String[]{"fill", "outline"} : new String[]{style};

        for (String candidatePicture : pictures) {
            if (candidatePicture == null) continue;

            for (String candidateStyle : styles) {
                for (int i = -1; i < FALLBACK_SIZES.length; i++) {
                    int candidateSize = i < 0 ? size : FALLBACK_SIZES[i];
                    if (i >= 0 && candidateSize == size) continue;

                    String candidate = "yt_" + candidateStyle + "_" + candidatePicture + "_" + color + "_" + candidateSize;
                    if (candidate.equals(name)) continue;

                    int id = ResourceUtils.identifier(candidate, ResourceType.DRAWABLE, context);
                    if (id != 0) return new IconByName(id, candidate, true);
                }
            }
        }

        return NO_ICON;
    }

    private static String aliasOf(String picture) {
        for (String[] alias : PICTURE_ALIASES) {
            if (alias[0].equals(picture) && !alias[1].equals(picture)) return alias[1];
        }
        return null;
    }

    /** Resource id of the white sibling of a black drawable name, or 0. */
    private static int whiteIconId(Context context, String blackName) {
        Integer cached = whiteIconIds.get(blackName);
        if (cached == null) {
            cached = ResourceUtils.identifier(blackName.replace(BLACK_MARK, WHITE_MARK), ResourceType.DRAWABLE, context);
            whiteIconIds.put(blackName, cached);
        }
        return cached;
    }

    /**
     * Called at the start of the method that turns a resource NAME (the server of the feed / the comments / the Shorts player
     * refers to images by name) into a resource id.
     * <p>
     * Why (dark theme): the icons that the server asks for are the black ones ("yt_outline_x_black_24"). The current apps
     * paint them with the color of the theme, this old app does not, so on the dark theme they show black on a dark
     * background (some icons were white only because the app has a white sibling of them). The patch adds a white sibling
     * ("..._white_...") for every black icon that has none, and on the dark theme the white one is returned instead.
     * The light theme is not touched.
     * <p>
     * Why (new names): the server also asks for icons that only newer apps have (for example "yt_outline_thumb_up_cairo_black_24"
     * for the like / dislike / reply icons under a comment). 16.40.36 resolves such a name to id 0, which is drawn as nothing at
     * all, on the light theme as well. For those names the icon of the same picture that this app has is returned
     * (see {@link #findSubstitute}).
     *
     * @return the id of the icon to use, or 0 to let the app resolve the name as usual.
     */
    public static int getDarkDrawableId(Context context, String type, String name) {
        diagTrigger(context); // DIAG
        int result = resolveDarkDrawableId(context, type, name);
        diagNameLookup(context, type, name, result); // DIAG
        return result;
    }

    private static int resolveDarkDrawableId(Context context, String type, String name) {
        try {
            if (context == null || name == null || !"drawable".equals(type)) return 0;

            IconByName icon = findIcon(context, name);
            if (icon.id == 0) return 0;

            // The light theme keeps the black icons.
            if (icon.name.contains(BLACK_MARK) && getDarkTextColor(context) != null) {
                int white = whiteIconId(context, icon.name);
                if (white != 0) return white;
            }

            return icon.substitute ? icon.id : 0;
        } catch (Exception ex) {
            LogHelper.printException(MissingResourcesPatch.class, "Failed to look up an icon by its name", ex);
            return 0;
        }
    }

    // endregion

    // region White thumbs (dark theme)

    /** Black thumb icons that the icon type table (id based) returns: yt_{outline|fill}_thumb_{up|down}_black_NN. */
    private static final Pattern THUMB_ICON_NAME = Pattern.compile("^yt_(?:outline|fill)_thumb_(?:up|down)_black_\\d{1,3}$");

    /** Resource id of a black thumb icon -> id of its white sibling (0 = leave the icon as it is). */
    private static final Map<Integer, Integer> whiteThumbIds = new ConcurrentHashMap<>();

    /**
     * Called with the result of the icon type -> drawable id table (the table of the black icons of the app).
     * <p>
     * Why: the like button of the video (and the like / dislike pictures that are looked up by icon type) get the black
     * thumb drawable from that table and are not painted with the color of the theme, so on the dark theme the like button was
     * black on a dark background. On the dark theme the white sibling of the thumb drawable is returned instead. Only the
     * thumbs are changed: every other picture of that table is painted by the app itself. The light theme is not touched.
     *
     * @param id resource id from the table.
     * @return the id to use.
     */
    public static int getDarkIconId(int id) {
        int result = resolveDarkIconId(id);
        diagIconLookup(id, result); // DIAG
        return result;
    }

    private static int resolveDarkIconId(int id) {
        try {
            if (id == 0) return 0;

            TextColorOfTheme last = lastTextColor;
            // Unknown theme (nothing was measured yet) or the light theme.
            if (last == null || last.darkColor == null) return id;

            Integer cached = whiteThumbIds.get(id);
            if (cached == null) {
                Context context = ReVancedUtils.getContext();
                // The app context is not known yet: leave the icon as it is and ask again next time.
                if (context == null) return id;

                int white = 0;
                String name = context.getResources().getResourceEntryName(id);
                if (name != null && THUMB_ICON_NAME.matcher(name).matches()) {
                    white = ResourceUtils.identifier(name.replace(BLACK_MARK, WHITE_MARK), ResourceType.DRAWABLE, context);
                }
                cached = white;
                whiteThumbIds.put(id, cached);
            }

            return cached != 0 ? cached : id;
        } catch (Exception ex) {
            LogHelper.printException(MissingResourcesPatch.class, "Failed to look up the white thumb icon", ex);
            return id;
        }
    }

    // endregion

    // region DIAG (temporary: remove when the comment icons, the like icon and the replies are fixed)

    private static int diagCommentIcons, diagButtonRows, diagThumbLoads, diagNameLookups, diagIconLookups;
    private static long diagStart;

    private static void diag(String message) {
        LogHelper.info(MissingResourcesPatch.class, "DIAG " + message);
    }

    private static String entry(Resources resources, int id) {
        try {
            return id == 0 ? "0" : Integer.toHexString(id) + "=" + resources.getResourceEntryName(id);
        } catch (Exception ex) {
            return Integer.toHexString(id) + "=?";
        }
    }

    private static boolean isThumb(String name) {
        return name != null && (name.contains("thumb_up") || name.contains("thumb_down") || name.contains("thumbs_up") || name.contains("thumbs_down"));
    }

    private static String callers(int skip) {
        StackTraceElement[] frames = new Throwable().getStackTrace();
        StringBuilder text = new StringBuilder();
        for (int i = skip; i < frames.length && i < skip + 7; i++) {
            if (i > skip) text.append(" < ");
            text.append(frames[i].getClassName()).append('.').append(frames[i].getMethodName()).append(':').append(frames[i].getLineNumber());
        }
        return text.toString();
    }

    /** Called with every drawable that Context.getDrawable loads (only the thumbs are written). */
    public static void onDrawableLoad(Context context, int id) {
        if (context != null) onDrawableLoad(context.getResources(), id, "Context.getDrawable");
    }

    /** Called with every drawable that Resources.getDrawable(id, theme) loads (only the thumbs are written). */
    public static void onDrawableLoad(Resources resources, int id) {
        onDrawableLoad(resources, id, "Resources.getDrawable");
    }

    private static void onDrawableLoad(Resources resources, int id, String how) {
        if (id == 0 || resources == null || diagThumbLoads >= 60) return;

        try {
            long now = System.currentTimeMillis();
            if (diagStart == 0) diagStart = now;
            if (now - diagStart > 15 * 60 * 1000L) {
                diagThumbLoads = 60;
                return;
            }

            String name = resources.getResourceEntryName(id);
            if (!isThumb(name)) return;

            diagThumbLoads++;
            diag("thumb drawable loaded: " + name + " via " + how + " from " + callers(3));
        } catch (Exception ignored) {
            // Not a resource of this app.
        }
    }

    private static void diagNameLookup(Context context, String type, String name, int result) {
        if (context == null || name == null) return;

        if (!isThumb(name)) {
            diagUnresolvedName(context, type, name, result);
            return;
        }

        if (diagNameLookups >= 40) return;

        diagNameLookups++;
        diag("name lookup: " + name + " -> " + entry(context.getResources(), result) + ", dark theme of this context: "
                + (getDarkTextColor(context) != null) + ", context: " + context.getClass().getSimpleName());
    }

    private static void diagIconLookup(int id, int result) {
        if (diagIconLookups >= 40 || id == 0) return;

        try {
            Context context = ReVancedUtils.getContext();
            if (context == null) return;

            String name = context.getResources().getResourceEntryName(id);
            if (!isThumb(name)) return;

            TextColorOfTheme last = lastTextColor;
            diagIconLookups++;
            diag("icon table: " + name + " -> " + entry(context.getResources(), result) + ", last theme: "
                    + (last == null ? "unknown" : last.darkColor == null ? "light" : "dark"));
        } catch (Exception ignored) {
            // Not a resource of this app.
        }
    }

    private static void diagCommentIcon(Context context, int drawable, int attribute, int tint, Drawable icon) {
        if (diagCommentIcons >= 12) return;

        diagCommentIcons++;
        Resources resources = context.getResources();
        diag("comment icon: drawable " + entry(resources, drawable) + ", attribute " + entry(resources, attribute)
                + ", tint " + Integer.toHexString(tint) + ", class " + icon.getClass().getSimpleName()
                + ", size " + icon.getIntrinsicWidth() + "x" + icon.getIntrinsicHeight()
                + ", dark theme: " + (getDarkTextColor(context) != null));
    }

    /** Called when the width of the reply box is 0 and the division is skipped. */
    public static void onEditTextWidthZero() {
        LogHelper.printException(MissingResourcesPatch.class, "The reply box has width 0, counted as 1");
    }

    /**
     * Called when the like / dislike / count views of a comment were bound (visible). Writes what they look like after the first
     * layout: size, visibility, alpha, drawable, and how many pixels the view really paints.
     */
    public static void debugCommentButtons(final ImageView like, final TextView count, final ImageView dislike) {
        try {
            if (diagButtonRows >= 5) return;

            final int row = ++diagButtonRows;
            like.postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        describeCommentButtons(row, like, count, dislike);
                    } catch (Throwable ex) {
                        diag("comment buttons #" + row + ": failed " + ex);
                    }
                }
            }, 1500);
        } catch (Throwable ex) {
            diag("comment buttons: failed " + ex);
        }
    }

    private static void describeCommentButtons(int row, ImageView like, TextView count, ImageView dislike) {
        Resources resources = like.getResources();
        StringBuilder text = new StringBuilder("comment buttons #" + row + ":");

        text.append(describeImage("like", like)).append(describeImage("dislike", dislike));
        text.append(" count[text=").append(count.getText()).append(" vis=").append(count.getVisibility())
                .append(' ').append(count.getWidth()).append('x').append(count.getHeight())
                .append(" at ").append(count.getLeft()).append(',').append(count.getTop())
                .append(" color=").append(Integer.toHexString(count.getCurrentTextColor())).append(']');

        if (like.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) like.getParent();
            text.append(" parent[").append(parent.getClass().getSimpleName()).append(' ').append(parent.getWidth()).append('x')
                    .append(parent.getHeight()).append(" at ").append(parent.getLeft()).append(',').append(parent.getTop());
            for (int i = 0; i < parent.getChildCount() && i < 12; i++) {
                View child = parent.getChildAt(i);
                text.append(" | ").append(child.getClass().getSimpleName()).append(' ').append(entry(resources, child.getId()))
                        .append(" vis=").append(child.getVisibility()).append(' ').append(child.getWidth()).append('x')
                        .append(child.getHeight()).append(" at ").append(child.getLeft());
            }
            text.append(']');
        }

        diag(text.toString());
    }

    private static String describeImage(String label, ImageView view) {
        Drawable drawable = view.getDrawable();
        int width = view.getWidth(), height = view.getHeight();

        StringBuilder text = new StringBuilder(" ").append(label).append("[vis=").append(view.getVisibility())
                .append(" shown=").append(view.isShown()).append(" alpha=").append(view.getAlpha())
                .append(" imageAlpha=").append(view.getImageAlpha()).append(' ').append(width).append('x').append(height)
                .append(" at ").append(view.getLeft()).append(',').append(view.getTop());

        ColorStateList tint = view.getImageTintList();
        text.append(" imageTint=").append(tint == null ? "none" : Integer.toHexString(tint.getDefaultColor()))
                .append(" filter=").append(view.getColorFilter() == null ? "none" : "set");

        if (drawable == null) {
            text.append(" drawable=null");
        } else {
            text.append(" drawable=").append(drawable.getClass().getSimpleName()).append(' ').append(drawable.getIntrinsicWidth())
                    .append('x').append(drawable.getIntrinsicHeight()).append(" alpha=").append(drawable.getAlpha());
        }

        if (width > 0 && height > 0 && width * height < 400000) {
            text.append(" paintedByView=").append(paintedPixels(view, null, width, height));

            if (drawable != null && drawable.getConstantState() != null) {
                Drawable copy = drawable.getConstantState().newDrawable().mutate();
                text.append(" paintedByDrawable=").append(paintedPixels(null, copy, width, height));
            }
        }

        return text.append(']').toString();
    }

    /** Paints a view (or a drawable) into a bitmap and returns "count of visible pixels / average color". */
    private static String paintedPixels(View view, Drawable drawable, int width, int height) {
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        try {
            Canvas canvas = new Canvas(bitmap);
            if (view != null) {
                view.draw(canvas);
            } else {
                drawable.setBounds(0, 0, width, height);
                drawable.draw(canvas);
            }

            int[] pixels = new int[width * height];
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height);

            int painted = 0;
            long red = 0, green = 0, blue = 0;
            for (int pixel : pixels) {
                if (Color.alpha(pixel) == 0) continue;
                painted++;
                red += Color.red(pixel);
                green += Color.green(pixel);
                blue += Color.blue(pixel);
            }

            return painted == 0 ? "0" : painted + "/avg#" + Integer.toHexString((int) (red / painted)) + "," + Integer.toHexString((int) (green / painted))
                    + "," + Integer.toHexString((int) (blue / painted));
        } finally {
            bitmap.recycle();
        }
    }

    // ----- Diagnostic 7: every second, dump the views of the comments / replies panel and the picture views that show icons -----

    private static WeakReference<Activity> diagActivity;
    private static long diagLastTrigger;
    private static boolean diagPolling;
    private static int diagTreeDumps, diagIconLines, diagLikeDumps, diagUnresolvedNames;
    private static boolean diagWatchPage;
    private static String diagLastSignature = "";
    private static final Set<String> diagSeen = Collections.synchronizedSet(new HashSet<String>());
    private static Handler diagHandler;

    private static final Runnable DIAG_POLL = new Runnable() {
        @Override
        public void run() {
            try {
                if (System.currentTimeMillis() - diagLastTrigger > 5 * 60 * 1000L) {
                    synchronized (MissingResourcesPatch.class) {
                        diagPolling = false;
                    }
                    return;
                }

                diagTick();
            } catch (Throwable ex) {
                diag("poll failed: " + ex);
            }

            diagHandler.postDelayed(this, 1000);
        }
    };

    /** Remembers the activity and starts the 1 second poll (it stops 5 minutes after the last call). */
    private static void diagTrigger(Context context) {
        try {
            Context current = context;
            while (current instanceof ContextWrapper && !(current instanceof Activity)) {
                current = ((ContextWrapper) current).getBaseContext();
            }

            synchronized (MissingResourcesPatch.class) {
                if (current instanceof Activity) diagActivity = new WeakReference<>((Activity) current);
                diagLastTrigger = System.currentTimeMillis();
                if (diagPolling || diagActivity == null) return;

                diagPolling = true;
                if (diagHandler == null) diagHandler = new Handler(Looper.getMainLooper());
            }

            diagHandler.postDelayed(DIAG_POLL, 1000);
        } catch (Throwable ignored) {
            // Diagnostic only.
        }
    }

    /** Names of drawables that the server asks for and that this app does not have (they are drawn as nothing). */
    private static void diagUnresolvedName(Context context, String type, String name, int result) {
        if (diagUnresolvedNames >= 300 || !"drawable".equals(type)) return;
        if (!diagSeen.add("name:" + name)) return;

        try {
            if (ResourceUtils.identifier(name, ResourceType.DRAWABLE, context) != 0) return;

            diagUnresolvedNames++;
            diag("name that this app does not have: " + name + " -> substitute " + entry(context.getResources(), result));
        } catch (Throwable ignored) {
            // Diagnostic only.
        }
    }

    private static void diagTick() {
        Activity activity = diagActivity == null ? null : diagActivity.get();
        if (activity == null || activity.isFinishing() || activity.getWindow() == null) return;

        View root = activity.getWindow().getDecorView();
        int panelId = activity.getResources().getIdentifier("engagement_panel", "id", activity.getPackageName());

        List<View> panels = new ArrayList<>();
        List<View> lists = new ArrayList<>();
        List<ImageView> icons = new ArrayList<>();
        diagCollect(root, panelId, panels, lists, icons, 0);

        diagWatchPage = false;
        for (ImageView icon : icons) diagIcon(icon);

        // The panels (comments, replies...) have the id engagement_panel. If a build does not have it, the lists of the watch page are used.
        List<View> targets = !panels.isEmpty() ? panels : (diagWatchPage ? lists : new ArrayList<View>());
        if (targets.isEmpty()) {
            // Closed: the next opening is dumped again (the cap counts openings, not the whole life of the process).
            diagTreeDumps = 0;
            diagLastSignature = "";
            return;
        }

        StringBuilder signature = new StringBuilder();
        for (View target : targets) signature.append(diagSummary(target)).append(';');

        String now = signature.toString();
        if (now.equals(diagLastSignature)) return;
        diagLastSignature = now;

        if (diagTreeDumps >= 12) return;
        diagTreeDumps++;

        StringBuilder out = new StringBuilder("tree dump #").append(diagTreeDumps).append(" (").append(targets.size())
                .append(panels.isEmpty() ? " list" : " engagement_panel").append(") at ")
                .append(System.currentTimeMillis() % 1000000).append('\n');
        for (View target : targets) {
            diagChain(target, out);
            diagDump(target, 0, new int[]{260}, out);
        }
        diagFlush(out);
    }

    private static void diagCollect(View view, int panelId, List<View> panels, List<View> lists, List<ImageView> icons, int depth) {
        if (depth > 60) return;

        if (panelId != 0 && view.getId() == panelId) panels.add(view);
        if (view.getClass().getName().endsWith("SwipeRefreshLayout")) lists.add(view);
        if (view instanceof ImageView && "ajoq".equals(view.getClass().getName())) icons.add((ImageView) view);

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child != null) diagCollect(child, panelId, panels, lists, icons, depth + 1);
            }
        }
    }

    /** One line for each picture view of the app (the Litho image) that is built from a resource: once per state. */
    private static void diagIcon(ImageView view) {
        String source = diagSourceName(view);
        // null: not a picture of the app. 0(...): a URL / bytes (a thumbnail, an avatar) or a name that this app does not have.
        if (source == null || source.startsWith("0(")) return;

        boolean dislike = source.contains("thumb_down");
        if (dislike) diagWatchPage = true;

        // Only the pictures of the like / dislike family: the others (the feed has hundreds) are not interesting.
        if (!dislike && !source.contains("thumb") && !source.contains("like")) return;

        String key = "icon:" + System.identityHashCode(view) + source + view.isShown();
        if (diagIconLines < 60 && diagSeen.add(key)) {
            diagIconLines++;
            diag("litho icon src=" + source + describeImage("view", view));
        }

        // The like button of the watch page is not one of the named pictures: dump what is around the dislike picture
        // (the same container has the like button, its count and the picture of the like).
        if (dislike && view.isShown() && diagLikeDumps < 6 && diagSeen.add("likebox:" + System.identityHashCode(view))) {
            diagLikeDumps++;

            View ancestor = view;
            for (int i = 0; i < 5 && ancestor.getParent() instanceof View; i++) ancestor = (View) ancestor.getParent();

            StringBuilder out = new StringBuilder("like button box #").append(diagLikeDumps).append('\n');
            diagChain(ancestor, out);
            diagDump(ancestor, 0, new int[]{140}, out);
            diagFlush(out);
        }
    }

    private static String diagSourceName(ImageView view) {
        if (!"ajoq".equals(view.getClass().getName())) return null;

        try {
            Field field = view.getClass().getDeclaredField("d");
            field.setAccessible(true);
            Object source = field.get(view);
            if (source == null) return "none";

            Method method = Class.forName("syu").getMethod("c", Context.class, Class.forName("aoht"));
            method.setAccessible(true);
            int id = (Integer) method.invoke(null, view.getContext(), source);
            return id == 0 ? "0(url, bytes or a name that this app does not have)" : entry(view.getResources(), id);
        } catch (Throwable ex) {
            return "?" + ex.getClass().getSimpleName();
        }
    }

    private static String diagSummary(View view) {
        StringBuilder text = new StringBuilder();
        text.append(view.isShown()).append(',').append(view.getWidth()).append('x').append(view.getHeight());

        List<View> recyclers = new ArrayList<>();
        diagFindRecyclers(view, recyclers, 0);
        for (View recycler : recyclers) {
            text.append('|').append(diagRecycler(recycler)).append(" children=").append(((ViewGroup) recycler).getChildCount());
        }

        return text.toString();
    }

    private static void diagFindRecyclers(View view, List<View> recyclers, int depth) {
        if (depth > 60) return;

        if (diagIsRecycler(view)) recyclers.add(view);

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child != null) diagFindRecyclers(child, recyclers, depth + 1);
            }
        }
    }

    private static boolean diagIsRecycler(View view) {
        for (Class<?> type = view.getClass(); type != null; type = type.getSuperclass()) {
            if ("android.support.v7.widget.RecyclerView".equals(type.getName())) return true;
        }
        return false;
    }

    /** The adapter of a RecyclerView of this app version: field "m" (class vy), item count "b()". */
    private static String diagRecycler(View recycler) {
        try {
            Class<?> type = recycler.getClass();
            while (type != null && !"android.support.v7.widget.RecyclerView".equals(type.getName())) type = type.getSuperclass();
            if (type == null) return "adapter=?";

            Field field = type.getDeclaredField("m");
            field.setAccessible(true);
            Object adapter = field.get(recycler);
            if (adapter == null) return "adapter=null";

            Method count = Class.forName("vy").getMethod("b");
            count.setAccessible(true);
            return "adapter=" + diagClassName(adapter.getClass()) + " items=" + count.invoke(adapter);
        } catch (Throwable ex) {
            return "adapter=?" + ex.getClass().getSimpleName();
        }
    }

    private static String diagClassName(Class<?> type) {
        String name = type.getName();
        return name.substring(name.lastIndexOf('.') + 1);
    }

    private static String diagId(View view) {
        int id = view.getId();
        if (id == 0 || id == -1) return "-";

        try {
            return view.getResources().getResourceEntryName(id);
        } catch (Exception ex) {
            return Integer.toHexString(id);
        }
    }

    private static String diagBrief(View view) {
        StringBuilder text = new StringBuilder(diagClassName(view.getClass())).append(' ').append(diagId(view)).append(' ')
                .append(view.getWidth()).append('x').append(view.getHeight()).append(" at ").append(view.getLeft()).append(',')
                .append(view.getTop());
        if (view.getVisibility() != 0) text.append(" vis=").append(view.getVisibility());
        if (view.getAlpha() != 1f) text.append(" alpha=").append(view.getAlpha());
        return text.toString();
    }

    /** The parents of the view, and the children of the first two of them. */
    private static void diagChain(View view, StringBuilder out) {
        out.append("chain:");

        ViewParent parent = view.getParent();
        View first = null, second = null;
        for (int i = 0; i < 8 && parent instanceof View; i++) {
            View ancestor = (View) parent;
            out.append(" < ").append(diagBrief(ancestor));
            if (i == 0) first = ancestor;
            if (i == 1) second = ancestor;
            parent = ancestor.getParent();
        }
        out.append('\n');

        diagChildren("children of the parent", first, out);
        diagChildren("children of the grandparent", second, out);
    }

    private static void diagChildren(String label, View parent, StringBuilder out) {
        if (!(parent instanceof ViewGroup)) return;

        ViewGroup group = (ViewGroup) parent;
        out.append(label).append(':');
        for (int i = 0; i < group.getChildCount() && i < 12; i++) {
            View child = group.getChildAt(i);
            if (child != null) out.append(" [").append(diagBrief(child)).append(']');
        }
        out.append('\n');
    }

    private static void diagDump(View view, int depth, int[] budget, StringBuilder out) {
        if (budget[0] <= 0) return;
        budget[0]--;

        for (int i = 0; i < depth && i < 40; i++) out.append(' ');
        out.append(diagBrief(view));

        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            String shown = text == null ? "" : text.toString().replace('\n', ' ');
            if (shown.length() > 24) shown = shown.substring(0, 24);
            out.append(" text='").append(shown).append("' color=").append(Integer.toHexString(((TextView) view).getCurrentTextColor()));
        }

        if (view instanceof ImageView) {
            ImageView image = (ImageView) view;
            Drawable drawable = image.getDrawable();
            out.append(" img=");
            if (drawable == null) {
                out.append("null");
            } else {
                out.append(drawable.getClass().getSimpleName()).append(' ').append(drawable.getIntrinsicWidth()).append('x')
                        .append(drawable.getIntrinsicHeight());
            }
            if (image.getImageTintList() != null) out.append(" tint=").append(Integer.toHexString(image.getImageTintList().getDefaultColor()));
            if (image.getColorFilter() != null) out.append(" filter");

            int width = view.getWidth(), height = view.getHeight();
            if (width > 0 && height > 0 && width * height < 160000) {
                try {
                    out.append(" painted=").append(paintedPixels(view, null, width, height));
                } catch (Throwable ex) {
                    out.append(" painted=?");
                }
            }

            String source = diagSourceName(image);
            if (source != null) out.append(" src=").append(source);
        }

        boolean recycler = diagIsRecycler(view);
        if (recycler) out.append(' ').append(diagRecycler(view));
        out.append('\n');

        if (!(view instanceof ViewGroup)) return;

        ViewGroup group = (ViewGroup) view;
        int count = group.getChildCount();
        // A list: the first three rows are enough.
        int limit = recycler ? Math.min(count, 3) : count;
        for (int i = 0; i < limit; i++) {
            View child = group.getChildAt(i);
            if (child != null) diagDump(child, depth + 1, budget, out);
        }

        if (limit < count) {
            for (int i = 0; i <= depth && i < 40; i++) out.append(' ');
            out.append("... ").append(count - limit).append(" more children\n");
        }
    }

    /** Writes a long text in pieces that the log accepts. */
    private static void diagFlush(StringBuilder out) {
        String text = out.toString();
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(text.length(), start + 3000);
            if (end < text.length()) {
                int newline = text.lastIndexOf('\n', end);
                if (newline > start) end = newline + 1;
            }

            diag(text.substring(start, end));
            start = end;
        }
    }

    // endregion
}
