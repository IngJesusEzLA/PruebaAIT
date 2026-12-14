package com.ait.commons.clients;

import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "driver")
public interface DriverClient {
}
