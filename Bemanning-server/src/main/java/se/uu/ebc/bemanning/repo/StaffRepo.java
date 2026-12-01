package se.uu.ebc.bemanning.repo;

import jakarta.persistence.TypedQuery;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.repository.query.Param;

import se.uu.ebc.bemanning.entity.Person;
import se.uu.ebc.bemanning.entity.staff.Staff;
import se.uu.ebc.bemanning.entity.OrganisationUnit;
import se.uu.ebc.bemanning.enums.EmploymentType;

import java.util.Set;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional(readOnly = true)
public interface StaffRepo extends JpaRepository<Staff, Long>, JpaSpecificationExecutor<Staff>{

	@Query("SELECT s FROM Staff AS s WHERE s.person = ?1")
	public List<Staff> findUserByPerson(Person person);

//	@Query("SELECT s FROM Staff AS s WHERE s.year = ?1")
	@Query("SELECT s FROM Staff AS s JOIN FETCH s.person WHERE s.year = ?1")
    public List<Staff> findByYear(String Year);

	@Query("SELECT s FROM Staff AS s WHERE s.person = ?1 and s.year = ?2")
	public List<Staff> findUserByPersonAndYear(Person person, String year);

	@Query("SELECT s.organisationUnit FROM Staff AS s WHERE s.person = ?1 and s.year = ?2")
	public Optional<OrganisationUnit> findOuByPersonAndYear(Person person, String year);

	@Query("SELECT s FROM Staff AS s WHERE s.person = ?1 and s.year = ?2 and s.position = ?3")
	public Staff findUserByPersonYearAndPosition(Person person, String year, EmploymentType position);

	@Query("SELECT distinct s.year as yr FROM Staff AS s order by yr DESC")
	public List<String> getStaffedYears();

	@Query("SELECT s FROM Staff AS s WHERE s.year = ?2 AND s.organisationUnit in ?1 order by s.person.familyName")
	public List<Staff> findUserByOuListAndYear(List<OrganisationUnit> ous, String year);

	@Query("SELECT s FROM Staff AS s WHERE s.year = ?3 AND s.person.givenName=?1 AND s.person.familyName=?2")
	public Set<Staff> findStaffByNameAndYear(String givenName, String familyName, String year);
}
