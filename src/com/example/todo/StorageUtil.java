package com.example.todo;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import java.io.IOException;
import java.util.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

public class StorageUtil {

    public static void saveData(ArrayList<Task> tasks) throws FileNotFoundException, IOException {
        FileOutputStream fos = new FileOutputStream("data.bin");
        DynamicByteBuffer bb = DynamicByteBuffer.allocate();
        
        bb.putInt(tasks.size());

        for(Task tk: tasks) {
            bb.putInt(tk.id);

            bb.putInt(tk.description.length());

            bb.put(stringToByteArray(tk.description));

            bb.putShort((short)(tk.isDone ? 1 : 0)); // short to align to 16 bytes for better readbility when opening file as UTF_16

            String dateString = DateFormatUtil.toStandardString(tk.createdAt);
            bb.putInt(dateString.length());

            bb.put(stringToByteArray(dateString));
        }

        bb.compact();
        fos.write(bb.array());
        
        fos.close();
    }
    

    public static ArrayList<Task> retrieveData() throws FileNotFoundException, IOException, DateTimeParseException {
        FileInputStream fis = new FileInputStream("data.bin");

        ArrayList<Task> tasks = new ArrayList<>();

        byte[] tasksRawBytes = fis.readAllBytes();

        DynamicByteBuffer dbb = DynamicByteBuffer.allocate(tasksRawBytes.length);
        dbb.put(tasksRawBytes);
        dbb.flip();

        int num_tasks = dbb.getInt();

        System.out.println(num_tasks);
        
        for(int i = 0; i < num_tasks; ++i) {
            Task tk = new Task();

            tk.id = dbb.getInt();

            int descriptionLength = dbb.getInt();

            tk.description = dbb.getString(descriptionLength);

            tk.isDone = dbb.getBoolean();

            int dateLength = dbb.getInt();

            tk.createdAt = DateFormatUtil.fromStandardString(dbb.getString(dateLength));
            tasks.add(tk);
        }

        fis.close();
        return tasks;
    }

    public static byte[] stringToByteArray(String s) {
        byte[] ret = new byte[(2 * s.length())];

        for(int i = 0; i < s.length(); ++i) {
            ret[2 * i] = (byte)(s.charAt(i) >> 8);
            ret[2 * i + 1] = (byte)(s.charAt(i));
        }

        return ret;
    }

    // Only for genereting data in new format from the old format
    public static ArrayList<Task> retrieveData(String string) throws FileNotFoundException, IOException, ParseException, DateTimeParseException {
        FileInputStream fis = new FileInputStream(string);

        ArrayList<Task> tasks = new ArrayList<>();

        byte[] tasksRawBytes = fis.readAllBytes();

        DynamicByteBuffer dbb = DynamicByteBuffer.allocate(tasksRawBytes.length);
        dbb.put(tasksRawBytes);
        dbb.flip();

        int num_tasks = dbb.getInt();

        System.out.println(num_tasks);
        
        for(int i = 0; i < num_tasks; ++i) {
            Task tk = new Task();

            tk.id = dbb.getInt();

            int descriptionLength = dbb.getInt();

            tk.description = dbb.getString(descriptionLength);

            tk.isDone = dbb.getBoolean();

            int dateLength = dbb.getInt();

            String createdAtString = dbb.getString(dateLength);

            SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", Locale.ENGLISH);
            Date date = sdf.parse(createdAtString); // gives java.util.Date

            Instant instant = date.toInstant();
            ZonedDateTime zoned = instant.atZone(ZoneId.of("Asia/Kolkata"));

            tk.createdAt = zoned;
            tasks.add(tk);
        }

        fis.close();
        return tasks;
    }
}
