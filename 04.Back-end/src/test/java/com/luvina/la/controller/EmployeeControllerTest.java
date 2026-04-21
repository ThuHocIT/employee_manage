package com.luvina.la.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.luvina.la.payload.ApiErrorMessage;
import com.luvina.la.payload.EmployeeResponse;
import com.luvina.la.service.EmployeeService;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class EmployeeControllerTest {

    @Mock
    private EmployeeService employeeService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new EmployeeController(employeeService)).build();
    }

    @Test
    void getEmployees_shouldReturnOk_andPassOnlyOrderParamsToService() throws Exception {
        when(employeeService.getEmployees(eq("An"), eq(1L), anyMap(), eq(0), eq(10)))
            .thenReturn(new EmployeeResponse(HttpStatus.OK.value(), 2L, List.of()));

        mockMvc.perform(get("/employees")
                        .param("employee_name", "An")
                        .param("department_id", "1")
                        .param("offset", "0")
                        .param("limit", "10")
                        .param("ord_employee_name", "ASC")
                        .param("ord_certification_level", "DESC")
                        .param("ord_end_date", "ASC")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                        .andExpect(jsonPath("$.code").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.totalRecords").value(2))
                .andExpect(jsonPath("$.employees", hasSize(0)));

        ArgumentCaptor<java.util.Map<String, String>> orderCaptor = ArgumentCaptor.forClass(java.util.Map.class);
        verify(employeeService).getEmployees(eq("An"), eq(1L), orderCaptor.capture(), eq(0), eq(10));
        org.junit.jupiter.api.Assertions.assertEquals(3, orderCaptor.getValue().size());
        org.junit.jupiter.api.Assertions.assertEquals("ASC", orderCaptor.getValue().get("ord_employee_name"));
        org.junit.jupiter.api.Assertions.assertEquals("DESC", orderCaptor.getValue().get("ord_certification_level"));
        org.junit.jupiter.api.Assertions.assertEquals("ASC", orderCaptor.getValue().get("ord_end_date"));
    }

    @Test
    void getEmployees_shouldReturnEr018_whenOffsetIsNegative() throws Exception {
        mockMvc.perform(get("/employees")
                        .param("offset", "-1")
                        .param("limit", "10")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.code").value(HttpStatus.INTERNAL_SERVER_ERROR.value()))
                .andExpect(jsonPath("$.message.code").value("ER018"))
                .andExpect(jsonPath("$.message.params", hasSize(1)))
                .andExpect(jsonPath("$.message.params[0]").value("オフセット"));

            verifyNoInteractions(employeeService);
            }

            @Test
            void getEmployees_shouldReturnEr018_whenLimitIsNotNumber() throws Exception {
            mockMvc.perform(get("/employees")
                    .param("offset", "0")
                    .param("limit", "abc")
                    .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(HttpStatus.INTERNAL_SERVER_ERROR.value()))
                .andExpect(jsonPath("$.message.code").value("ER018"))
                .andExpect(jsonPath("$.message.params", hasSize(1)))
                .andExpect(jsonPath("$.message.params[0]").value("リミット"));

            verify(employeeService, never()).getEmployees(isNull(), isNull(), anyMap(), anyInt(), anyInt());
    }

    @Test
    void getEmployees_shouldReturnEr006_whenEmployeeNameReaches125Chars() throws Exception {
        String longName = IntStream.range(0, 125).mapToObj(index -> "a").collect(Collectors.joining());

        mockMvc.perform(get("/employees")
                        .param("employee_name", longName)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(HttpStatus.INTERNAL_SERVER_ERROR.value()))
                .andExpect(jsonPath("$.message.code").value("ER006"))
                .andExpect(jsonPath("$.message.params", hasSize(2)))
                .andExpect(jsonPath("$.message.params[0]").value("氏名"))
                .andExpect(jsonPath("$.message.params[1]").value("125"));

        verifyNoInteractions(employeeService);
    }
}





