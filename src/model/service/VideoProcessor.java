package model.service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

public class VideoProcessor 
{
    // LocalTime.toString() bỏ giây khi = 0 ("00:05"), FFmpeg sẽ hiểu nhầm thành 5 giây
    private static final DateTimeFormatter FFMPEG_TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    public static File cutVideo(File inputFile, LocalTime startTime, LocalTime endTime, String outputPath) throws IOException {
        String command = String.format("ffmpeg -i \"%s\" -ss %s -to %s -c copy \"%s\"",
                inputFile.getAbsolutePath(),
                startTime.format(FFMPEG_TIME),
                endTime.format(FFMPEG_TIME),
                outputPath);

        executeCommand(command);
        return new File(outputPath);
    }

    public static void mergeVideos(List<File> videoFiles, String outputFile) throws IOException {
        File listFile = new File("filelist.txt");
        try (FileWriter writer = new FileWriter(listFile)) {
            for (File video : videoFiles) {
            	String path = video.getAbsolutePath().replace("\\", "/");
                writer.write("file '" + path + "'\n");
            }
        }

        String command = String.format("ffmpeg -f concat -safe 0 -i \"%s\" -c copy \"%s\"",
                listFile.getAbsolutePath(),
                outputFile);

        executeCommand(command);
    }

    public static void executeCommand(String command) throws IOException {
        ProcessBuilder builder = new ProcessBuilder();
        builder.command("cmd.exe", "/c", command);
        builder.redirectErrorStream(true);

        Process process = builder.start();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        }

        try {
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new IOException("Lỗi khi chạy FFmpeg (exit code = " + exitCode + ")");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("FFmpeg bị gián đoạn", e);
        }
    }
}