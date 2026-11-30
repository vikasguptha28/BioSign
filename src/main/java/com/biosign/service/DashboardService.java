package com.biosign.service;

import com.biosign.dto.DashboardDTO;

public interface DashboardService {

    DashboardDTO getDashboardByEmail(String email);

}