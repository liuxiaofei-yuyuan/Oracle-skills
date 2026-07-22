package com.oracle.skills.resource;

import com.oracle.skills.model.ImportResponse;
import com.oracle.skills.service.IndexService;
import com.oracle.skills.util.ZipUtil;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

@Path("/document")
@Produces(MediaType.APPLICATION_JSON)
public class DocumentResource {

    private final IndexService indexService;

    public DocumentResource(IndexService indexService) {
        this.indexService = indexService;
    }

    /**
     * 上传PDF并导入Milvus
     */
    @POST
    @Path("/import")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Response uploadPdf(

            @FormDataParam("file")
            InputStream inputStream,

            @FormDataParam("file")
            FormDataContentDisposition fileInfo) {

        if (inputStream == null) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ImportResponse(false,
                            "请选择PDF文件"))
                    .build();

        }

        File tempFile = null;

        try {

            tempFile = File.createTempFile(
                    "oracle-skills-",
                    ".pdf");

            copy(inputStream, tempFile);

            indexService.importPdf(
                    tempFile);

            return Response.ok(

                    new ImportResponse(
                            true,
                            "导入成功")

            ).build();

        } catch (Exception e) {

            e.printStackTrace();

            return Response.serverError()

                    .entity(

                            new ImportResponse(
                                    false,
                                    e.getMessage())

                    ).build();

        } finally {

            if (tempFile != null &&
                    tempFile.exists()) {

                tempFile.delete();

            }

        }

    }
    
    @POST
    @Path("/importSkill")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Response importSkill(
            @FormDataParam("file")
            InputStream input,

            @FormDataParam("file")
            FormDataContentDisposition info) throws IOException{
    	File zip=
    	        File.createTempFile(
    	                "skill",
    	                ".zip");

    	copy(input,zip);

    	File dir=
    	        ZipUtil.unzip(zip);

    	indexService.importDirectory(dir);

    	return Response.ok(
    	        new ImportResponse(
    	                true,
    	                "Skill导入成功"))
    	        .build();
    }

    /**
     * 保存上传文件
     */
    private void copy(InputStream in,
                      File file)
            throws IOException {

        try (FileOutputStream out =
                     new FileOutputStream(file)) {

            byte[] buffer =
                    new byte[8192];

            int len;

            while ((len = in.read(buffer)) != -1) {

                out.write(buffer, 0, len);

            }

        }

    }

}