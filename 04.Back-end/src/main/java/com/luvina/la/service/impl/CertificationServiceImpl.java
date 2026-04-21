package com.luvina.la.service.impl;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * CertificationServiceImpl.java, 4/20/2026
 */

import com.luvina.la.dto.CertificationDTO;
import com.luvina.la.entity.Certification;
import com.luvina.la.payload.ApiErrorMessage;
import com.luvina.la.payload.CertificationResponse;
import com.luvina.la.payload.ErrorResponse;
import com.luvina.la.repository.CertificationRepository;
import com.luvina.la.service.CertificationService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * Service xử lý nghiệp vụ liên quan đến chứng chỉ.
 * Lớp này lấy dữ liệu từ database, chuyển đổi sang DTO và trả về cho client.
 * Khi có lỗi, service trả về ErrorResponse với mã ER023.
 */
@Service
public class CertificationServiceImpl implements CertificationService {

    /** Mã thành công theo chuẩn HTTP. */
    private static final int CODE_SUCCESS = HttpStatus.OK.value();

    /** Mã lỗi máy chủ theo chuẩn HTTP. */
    private static final int CODE_ERROR = HttpStatus.INTERNAL_SERVER_ERROR.value();

    /** Repository truy vấn dữ liệu chứng chỉ. */
    private final CertificationRepository certificationRepository;

    /**
     * Constructor khởi tạo CertificationServiceImpl.
     *
     * @param certificationRepository Repository xử lý truy vấn chứng chỉ
     */
    public CertificationServiceImpl(CertificationRepository certificationRepository) {
        this.certificationRepository = certificationRepository;
    }

    /**
     * Lấy danh sách chứng chỉ theo thứ tự level giảm dần (5 -> 1).
     *
     * @return Object
     *         - CertificationResponse: response thành công chứa danh sách chứng chỉ
     *         - ErrorResponse: response lỗi với mã ER023
     */
    @Override
    public Object getAllCertifications() {
        try {
            List<Certification> certifications = certificationRepository.findAllByOrderByCertificationLevelDesc();

            List<CertificationDTO> certificationDTOs = new ArrayList<>();
            for (Certification certification : certifications) {
                certificationDTOs.add(new CertificationDTO(
                    certification.getCertificationId(),
                    certification.getCertificationName()
                ));
            }

            return new CertificationResponse(CODE_SUCCESS, certificationDTOs);
        } catch (Exception e) {
            ApiErrorMessage errorMessage = new ApiErrorMessage("ER023", new ArrayList<>());
            return new ErrorResponse(CODE_ERROR, errorMessage);
        }
    }
}
