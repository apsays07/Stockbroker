package com.riseup.auth.dto.response;

import java.util.List;

public record ActiveSessionResponse(
    List<SessionResponse> sessions
) {}
