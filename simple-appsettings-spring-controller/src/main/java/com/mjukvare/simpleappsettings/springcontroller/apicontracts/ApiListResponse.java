package com.mjukvare.simpleappsettings.springcontroller.apicontracts;

import java.util.List;

public record ApiListResponse<T>(List<T> data) {
}
