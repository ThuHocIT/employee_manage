package com.luvina.la.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.luvina.la.dto.EmployeeDisplayDTO;
import com.luvina.la.payload.EmployeeResponse;
import com.luvina.la.repository.EmployeeRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    private EmployeeServiceImpl employeeService;

    @BeforeEach
    void setUp() {
        employeeService = new EmployeeServiceImpl(employeeRepository);
    }

    @Test
    void getEmployees_shouldReturnEmployees_whenInputIsValid() {
        EmployeeDisplayDTO projection = org.mockito.Mockito.mock(EmployeeDisplayDTO.class);
        when(projection.getEmployeeId()).thenReturn(1L);
        when(projection.getEmployeeName()).thenReturn("Nguyen Van A");
        when(projection.getEmployeeBirthDate()).thenReturn(LocalDate.of(1990, 1, 1));
        when(projection.getDepartmentName()).thenReturn("DEV1");
        when(projection.getEmployeeEmail()).thenReturn("a@example.com");
        when(projection.getEmployeeTelephone()).thenReturn("0900000000");
        when(projection.getCertificationName()).thenReturn("JLPT N2");
        when(projection.getEndDate()).thenReturn(LocalDate.of(2026, 12, 31));
        when(projection.getScore()).thenReturn(new BigDecimal("80.5"));

        when(employeeRepository.countDisplayEmployees("An", 1L)).thenReturn(1L);
        when(employeeRepository.findDisplayEmployees(
                eq("An"),
                eq(1L),
                eq("DESC"),
                eq("ASC"),
                eq("DESC"),
                eq(0),
                eq(10)
        )).thenReturn(List.of(projection));

        Map<String, String> orderParams = new LinkedHashMap<>();
        orderParams.put("ord_employee_name", "DESC");
        orderParams.put("ord_certification_level", "ASC");
        orderParams.put("ord_end_date", "DESC");

        EmployeeResponse response = employeeService.getEmployees("An", 1L, orderParams, 0, 10);

        assertEquals(HttpStatus.OK.value(), response.getCode());
        assertEquals(1L, response.getTotalRecords());
        assertEquals(1, response.getEmployees().size());
        assertEquals("Nguyen Van A", response.getEmployees().get(0).getEmployeeName());
        assertEquals("DEV1", response.getEmployees().get(0).getDepartmentName());
        assertEquals("JLPT N2", response.getEmployees().get(0).getCertificationName());
        verify(employeeRepository).countDisplayEmployees("An", 1L);
        verify(employeeRepository).findDisplayEmployees("An", 1L, "DESC", "ASC", "DESC", 0, 10);
    }

    @Test
    void getEmployees_shouldReturnEr021_whenOrderParamInvalid() {
        Map<String, String> orderParams = new LinkedHashMap<>();
        orderParams.put("ord_employee_name", "UP");

        EmployeeResponse response = employeeService.getEmployees(null, null, orderParams, 0, 10);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getCode());
        assertEquals("ER021", response.getMessage().getCode());
        assertEquals("ord_employee_name", response.getMessage().getParams().get(0));
        assertEquals(0L, response.getTotalRecords());
        assertTrue(response.getEmployees().isEmpty());
        verify(employeeRepository, never()).countDisplayEmployees(any(), any());
    }

    @Test
    void getEmployees_shouldReturnEmptyResult_whenCountIsZero() {
        when(employeeRepository.countDisplayEmployees(null, null)).thenReturn(0L);

        EmployeeResponse response = employeeService.getEmployees(null, null, Map.of(), 0, 10);

        assertEquals(HttpStatus.OK.value(), response.getCode());
        assertEquals(0L, response.getTotalRecords());
        assertTrue(response.getEmployees().isEmpty());
        verify(employeeRepository).countDisplayEmployees(null, null);
        verify(employeeRepository, never()).findDisplayEmployees(any(), any(), any(), any(), any(), anyInt(), anyInt());
    }
}




