package com.businessmanager.service;

import com.businessmanager.entity.Sale;
import java.io.ByteArrayInputStream;

public interface PdfService {
    ByteArrayInputStream generateInvoice(Sale sale);
}