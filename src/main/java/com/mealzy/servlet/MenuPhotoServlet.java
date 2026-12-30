package com.mealzy.servlet;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.UUID;
import javax.imageio.*;
import javax.imageio.stream.MemoryCacheImageInputStream;

public class MenuPhotoServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    static String image(HttpServletRequest request) throws IOException, ServletException {
        String type = request.getContentType();
        Part part = type != null && type.startsWith("multipart/form-data")
                ? request.getPart("photo") : null;
        if (part == null || part.getSubmittedFileName() == null || part.getSubmittedFileName().isEmpty())
            return request.getParameter("imageUrl");
        if (part.getSize() == 0 || part.getSize() > 5242880) throw new IOException("Invalid size");
        try (InputStream stream = part.getInputStream()) {
            return request.getContextPath() + "/menu-photos/" + store(stream);
        }
    }

    static String store(InputStream data) throws IOException {
        BufferedImage source;
        try (var input = new MemoryCacheImageInputStream(data)) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IOException("Invalid image");
            var reader = readers.next();
            try {
                if (!reader.getFormatName().matches("(?i)jpeg|png")) throw new IOException("Unsupported format");
                reader.setInput(input, true, true);
                int w = reader.getWidth(0), h = reader.getHeight(0);
                if (w<=0 || h<=0 || w>10000 || h>10000 || (long)w*h>24000000)
                    throw new IOException("Image too large");
                var options = reader.getDefaultReadParam();
                int step = Math.max(1, Math.max(w,h)/1600);
                options.setSourceSubsampling(step,step,0,0);
                source = reader.read(0,options);
            } finally { reader.dispose(); }
        }
        double scale = Math.min(1, 1600.0 / Math.max(source.getWidth(),source.getHeight()));
        BufferedImage photo = new BufferedImage(Math.max(1,(int)(source.getWidth()*scale)),
            Math.max(1,(int)(source.getHeight()*scale)), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = photo.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(source,0,0,photo.getWidth(),photo.getHeight(),Color.WHITE,null);
        } finally { g.dispose(); }
        String name = UUID.randomUUID()+".jpg";
        var output = new ByteArrayOutputStream();
        if (!ImageIO.write(photo,"jpg",output)) throw new IOException("JPEG unavailable");
        try (var db = com.mealzy.DBConnection.getConnection()) {
            if (db == null) throw new IOException("Photo storage unavailable");
            try (var ps=db.prepareStatement("INSERT INTO menu_photos(filename,photo) VALUES (?,?)")) {
                ps.setString(1,name);
                ps.setBytes(2,output.toByteArray());
                ps.executeUpdate();
            }
        } catch (java.sql.SQLException e) { throw new IOException("Photo storage failed",e); }
        return name;
    }

    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();
        if (path == null || !path.matches("/[a-f0-9-]{36}\\.jpg")) { resp.sendError(404); return; }
        try (var db = com.mealzy.DBConnection.getConnection()) {
            if (db == null) {resp.sendError(503); return;}
            try (var ps=db.prepareStatement("SELECT photo FROM menu_photos WHERE filename=?")) {
                ps.setString(1,path.substring(1));
                try(var rs=ps.executeQuery()) {
                    if(!rs.next()){resp.sendError(404);return;}
                    byte[] data=rs.getBytes(1);
                    resp.setContentType("image/jpeg");
                    resp.setContentLength(data.length);
                    resp.getOutputStream().write(data);
                }
            }
        } catch(java.sql.SQLException e){resp.sendError(503);}
    }
}
