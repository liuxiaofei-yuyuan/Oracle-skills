package com.oracle.skills.util;

import java.io.*;
import java.nio.file.Files;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class ZipUtil {

    public static File unzip(File zipFile)
            throws IOException {

        File tempDir =
                Files.createTempDirectory(
                        "oracle-skills-")
                        .toFile();

        try(ZipInputStream zis =
                    new ZipInputStream(
                            new FileInputStream(zipFile))){

            ZipEntry entry;

            while((entry=zis.getNextEntry())!=null){

                File outFile =
                        new File(tempDir,
                                entry.getName());

                if(entry.isDirectory()){

                    outFile.mkdirs();

                    continue;

                }

                outFile.getParentFile().mkdirs();

                try(FileOutputStream out =
                            new FileOutputStream(outFile)){

                    byte[] buffer =
                            new byte[8192];

                    int len;

                    while((len=zis.read(buffer))!=-1){

                        out.write(buffer,0,len);

                    }

                }

            }

        }

        return tempDir;

    }

}