package se.uu.ebc.bemanning.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.List;

import se.uu.ebc.bemanning.entity.assignment.CourseStaffing;

@Repository
@Transactional(readOnly = true)
public interface CourseStaffingRepo extends JpaRepository<CourseStaffing, Long>, JpaSpecificationExecutor<CourseStaffing>{


 	@Query("SELECT cs FROM CourseStaffing AS cs WHERE (cs.courseInstance.instanceCode=?2 AND cs.courseInstance.course.code=?1 AND cs.courseInstance.year=?3 AND cs.staff.person.givenName=?4 and cs.staff.person.familyName=?5)")
 	Optional<CourseStaffing> findByCourseIntanceAndPerson(String courseCode, String instanceCode, String year, String givenName, String familyName);
    // findById(Long id) is inherited from JpaRepository and returns Optional<CourseStaffing>

// 	@Query("SELECT cs FROM CourseStaffing AS cs JOIN FETCH cs.staff AS s JOIN FETCH cs.courseInstance AS ci JOIN FETCH assigningDept as d WHERE (cs.courseInstance.year=?1)")
 	@Query("SELECT cs FROM CourseStaffing AS cs WHERE (cs.courseInstance.year=?1)")
 	List<CourseStaffing> findCourseStaffingByYear(String year);

}
