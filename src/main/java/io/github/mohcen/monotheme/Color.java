package io.github.mohcen.monotheme;

import java.util.Locale;
import java.util.regex.Pattern;

record Color(int red, int green, int blue) {

    static final Color WHITE = new Color(255, 255, 255);
    static final Color INK = new Color(28, 25, 23);
    static final double READABLE = 4.5;

    private static final Pattern HEX = Pattern.compile("#([0-9a-fA-F]{3}|[0-9a-fA-F]{6})");

    static Color parse(String value) {
        if (!HEX.matcher(value).matches()) {
            throw new IllegalArgumentException("not a hex colour");
        }
        String hex = value.substring(1);
        if (hex.length() == 3) {
            hex = "" + hex.charAt(0) + hex.charAt(0) + hex.charAt(1) + hex.charAt(1) + hex.charAt(2) + hex.charAt(2);
        }
        int rgb = Integer.parseInt(hex, 16);
        return new Color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255);
    }

    double contrast(Color other) {
        double a = luminance();
        double b = other.luminance();
        return (Math.max(a, b) + 0.05) / (Math.min(a, b) + 0.05);
    }

    Color textOn() {
        return contrast(WHITE) >= READABLE || contrast(WHITE) >= contrast(INK) ? WHITE : INK;
    }

    Color readableOn(Color surface) {
        Color target = surface.luminance() > 0.18 ? new Color(0, 0, 0) : WHITE;
        for (int step = 0; step < 20; step++) {
            Color candidate = mix(target, step * 0.05);
            if (candidate.contrast(surface) >= READABLE) {
                return candidate;
            }
        }
        return target;
    }

    Color mix(Color other, double share) {
        return new Color(
                channel(red, other.red, share),
                channel(green, other.green, share),
                channel(blue, other.blue, share));
    }

    Color rotate(double degrees) {
        double r = red / 255.0;
        double g = green / 255.0;
        double b = blue / 255.0;
        double max = Math.max(r, Math.max(g, b));
        double min = Math.min(r, Math.min(g, b));
        double chroma = max - min;
        if (chroma == 0) {
            return this;
        }
        double hue = max == r ? (g - b) / chroma : max == g ? (b - r) / chroma + 2 : (r - g) / chroma + 4;
        double sector = (((hue + degrees / 60) % 6) + 6) % 6;
        double middle = chroma * (1 - Math.abs(sector % 2 - 1));
        double[][] sectors = {{chroma, middle, 0}, {middle, chroma, 0}, {0, chroma, middle},
                {0, middle, chroma}, {middle, 0, chroma}, {chroma, 0, middle}};
        double[] rgb = sectors[(int) sector];
        return new Color((int) Math.round((rgb[0] + min) * 255), (int) Math.round((rgb[1] + min) * 255),
                (int) Math.round((rgb[2] + min) * 255));
    }

    String hex() {
        return String.format(Locale.ROOT, "#%02x%02x%02x", red, green, blue);
    }

    private double luminance() {
        return 0.2126 * linear(red) + 0.7152 * linear(green) + 0.0722 * linear(blue);
    }

    private static int channel(int from, int to, double share) {
        return (int) Math.round(from + (to - from) * share);
    }

    private static double linear(int channel) {
        double c = channel / 255.0;
        return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }
}
