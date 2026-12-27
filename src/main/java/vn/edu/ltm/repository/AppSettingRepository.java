package vn.edu.ltm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ltm.entity.AppSetting;

public interface AppSettingRepository extends JpaRepository<AppSetting, String> {}
