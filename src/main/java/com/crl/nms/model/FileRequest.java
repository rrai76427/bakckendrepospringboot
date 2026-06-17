package com.crl.nms.model;

/**
 *
 * @author Sneha Prajapati
 */

public class FileRequest {
    private String inputFileUrl;
    private String outputFileUrl;

    public String getInputFileUrl(){
        return inputFileUrl;
    }

    public void setInputFileUrl(String inputFileUrl) {
        this.inputFileUrl = inputFileUrl;
    }

    public String getOutputFileUrl(){
        return outputFileUrl;
    }

    public void setOutputFileUrl(String outputFileUrl) {
        this.outputFileUrl = outputFileUrl;
    }
}
