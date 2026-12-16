package app.freefall.mobile;
import android.graphics.drawable.GradientDrawable;
import android.content.Context;
import android.content.res.Configuration;
public final class FreefallTheme {
 public final int canopy, canopyHi, canopyDeep, ink, ink2, surface, sunken, hold, cutaway, landed;
 public FreefallTheme(Context c) {
 boolean d=(c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
 canopy=d?0xffff7246:0xffff6233; canopyHi=d?0xffff9c73:0xffff8f61; canopyDeep=d?0xfff0582b:0xffe34a1c;
 ink=d?0xfff3f4f7:0xff15171c; ink2=d?0xffa4a9b5:0xff5a606c; surface=d?0xff1d1f26:0xffffffff; sunken=d?0xff15171c:0xfff2f3f5;
 hold=d?0xffffbb2e:0xfff2a600; cutaway=d?0xffff5577:0xffe3365a; landed=d?0xff38c98b:0xff1fa971;
 }
 public static final int BREATH_MS=3600, BUDDY_DP=28, BUBBLE_DP=14;
 public static long flightMs(float distanceDp){return (long)(1000*Math.min(1.2,Math.max(.55,distanceDp/900.0)));}
 public GradientDrawable buddy(float density){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{canopyHi,canopy,canopyDeep});g.setCornerRadius(14*density);return g;}
}
