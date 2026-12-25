package com.musthafa.voicetyper;

import android.app.Activity;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class Exporter {

    public interface Done {
        void onDone(boolean ok, String message);
    }

    public static boolean canWriteDirectly() {
        return Build.VERSION.SDK_INT >= 29;
    }

    public static void write(Activity a, String displayName, String mime, byte[] data, Done done) {
        try {
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, displayName);
            cv.put(MediaStore.MediaColumns.MIME_TYPE, mime);
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            Uri uri = a.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) {
                done.onDone(false, "Could not create the file.");
                return;
            }
            OutputStream out = a.getContentResolver().openOutputStream(uri);
            out.write(data);
            out.close();
            done.onDone(true, "Saved " + displayName + " in Downloads.");
        } catch (Exception e) {
            done.onDone(false, "Could not save the file.");
        }
    }

    public static byte[] pdf(String text) throws Exception {
        android.graphics.pdf.PdfDocument doc = new android.graphics.pdf.PdfDocument();
        android.text.TextPaint paint = new android.text.TextPaint();
        paint.setAntiAlias(true);
        paint.setTextSize(12f);
        paint.setColor(0xFF000000);
        int pageW = 595;
        int pageH = 842;
        int margin = 40;
        android.text.StaticLayout layout = android.text.StaticLayout.Builder
                .obtain(text, 0, text.length(), paint, pageW - 2 * margin)
                .setAlignment(android.text.Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(2f, 1f)
                .build();
        int total = layout.getHeight();
        int usable = pageH - 2 * margin;
        int page = 0;
        int y = 0;
        while (y < total || page == 0) {
            android.graphics.pdf.PdfDocument.PageInfo info =
                    new android.graphics.pdf.PdfDocument.PageInfo.Builder(pageW, pageH, page + 1).create();
            android.graphics.pdf.PdfDocument.Page p = doc.startPage(info);
            android.graphics.Canvas c = p.getCanvas();
            c.save();
            c.clipRect(margin, margin, pageW - margin, pageH - margin);
            c.translate(margin, margin - y);
            layout.draw(c);
            c.restore();
            doc.finishPage(p);
            page++;
            y += usable;
            if (page > 400) break;
        }
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        doc.writeTo(bos);
        doc.close();
        return bos.toByteArray();
    }

    private static void put(ZipOutputStream z, String name, byte[] data, boolean store) throws Exception {
        ZipEntry e = new ZipEntry(name);
        if (store) {
            CRC32 crc = new CRC32();
            crc.update(data);
            e.setMethod(ZipEntry.STORED);
            e.setSize(data.length);
            e.setCrc(crc.getValue());
        }
        z.putNextEntry(e);
        z.write(data);
        z.closeEntry();
    }

    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static byte[] epub(String title, String text) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ZipOutputStream z = new ZipOutputStream(bos);
        put(z, "mimetype", "application/epub+zip".getBytes("UTF-8"), true);

        String container = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<container version=\"1.0\" xmlns=\"urn:oasis:names:tc:opendocument:xmlns:container\">\n"
                + "<rootfiles><rootfile full-path=\"OEBPS/content.opf\" media-type=\"application/oebps-package+xml\"/></rootfiles>\n"
                + "</container>\n";
        put(z, "META-INF/container.xml", container.getBytes("UTF-8"), false);

        String safeTitle = esc(title);
        String opf = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<package xmlns=\"http://www.idpf.org/2007/opf\" version=\"3.0\" unique-identifier=\"id\">\n"
                + "<metadata xmlns:dc=\"http://purl.org/dc/elements/1.1/\">\n"
                + "<dc:identifier id=\"id\">voicetyper-" + Math.abs(title.hashCode()) + "</dc:identifier>\n"
                + "<dc:title>" + safeTitle + "</dc:title>\n"
                + "<dc:language>ml</dc:language>\n"
                + "</metadata>\n"
                + "<manifest><item id=\"c1\" href=\"chapter.xhtml\" media-type=\"application/xhtml+xml\"/></manifest>\n"
                + "<spine><itemref idref=\"c1\"/></spine>\n"
                + "</package>\n";
        put(z, "OEBPS/content.opf", opf.getBytes("UTF-8"), false);

        StringBuilder body = new StringBuilder();
        String[] paras = text.split("\n");
        for (String para : paras) {
            if (para.trim().length() == 0) {
                body.append("<p>&#160;</p>\n");
            } else {
                body.append("<p>").append(esc(para)).append("</p>\n");
            }
        }
        String xhtml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<!DOCTYPE html>\n"
                + "<html xmlns=\"http://www.w3.org/1999/xhtml\" xml:lang=\"ml\">\n"
                + "<head><meta charset=\"UTF-8\"/><title>" + safeTitle + "</title></head>\n"
                + "<body>\n" + body + "</body>\n</html>\n";
        put(z, "OEBPS/chapter.xhtml", xhtml.getBytes("UTF-8"), false);

        z.close();
        return bos.toByteArray();
    }


    public static byte[] png(String text) throws Exception {
        int width = 800;
        int pad = 40;
        int maxH = 9000;
        int size = 30;
        android.text.TextPaint paint = new android.text.TextPaint();
        paint.setAntiAlias(true);
        paint.setColor(0xFF000000);
        android.text.StaticLayout layout = null;
        for (int attempt = 0; attempt < 6; attempt++) {
            paint.setTextSize(size);
            layout = android.text.StaticLayout.Builder
                    .obtain(text, 0, text.length(), paint, width - 2 * pad)
                    .setAlignment(android.text.Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(4f, 1f)
                    .build();
            if (layout.getHeight() + 2 * pad <= maxH) break;
            size = Math.max(12, size - 4);
        }
        int height = Math.min(maxH, layout.getHeight() + 2 * pad);
        android.graphics.Bitmap bmp = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888);
        android.graphics.Canvas c = new android.graphics.Canvas(bmp);
        c.drawColor(0xFFFFFFFF);
        c.save();
        c.clipRect(pad, pad, width - pad, height - pad);
        c.translate(pad, pad);
        layout.draw(c);
        c.restore();
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, bos);
        bmp.recycle();
        return bos.toByteArray();
    }

    public static String safeName(String base) {
        String s = base == null ? "" : base.replaceAll("[^A-Za-z0-9 _-]", "").trim();
        if (s.length() == 0) s = "voice-typer";
        return s;
    }
}
