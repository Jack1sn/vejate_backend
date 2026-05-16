package com.vejate.vejate_backend.dto.request;

import com.vejate.vejate_backend.entity.StatusRecarga;

public class StatusRecargaDTO {

    private StatusRecarga status;

    public StatusRecarga getStatus() {
        return status;
    }

    public void setStatus(StatusRecarga status) {
        this.status = status;
    }
}