package com.biosign.service;

import java.io.IOException;

public interface PdfSignService {

    String signPdf(int pageNumber,
                   float x,
                   float y,
                   float width,
                   float height,
                   String pdfPath) throws IOException;
}