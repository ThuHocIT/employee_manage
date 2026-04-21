package com.luvina.la.repository;

/**
 * Copyright(C) 2026 Luvina Software Company
 * <p>
 * CertificationRepository.java, 4/20/2026
 */

import com.luvina.la.entity.Certification;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface xử lý truy vấn database cho chứng chỉ.
 */
@Repository
public interface CertificationRepository extends CrudRepository<Certification, Long> {

	/**
	 * Lấy danh sách chứng chỉ đã sắp xếp theo cấp độ giảm dần (5 -> 1).
	 *
	 * @return Danh sách chứng chỉ theo thứ tự hiển thị trên UI
	 */
	List<Certification> findAllByOrderByCertificationLevelDesc();
}
