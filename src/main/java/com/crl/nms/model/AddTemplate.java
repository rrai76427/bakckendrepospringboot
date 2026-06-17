package com.crl.nms.model;

import lombok.*;
import java.util.List;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AddTemplate {
	
	public String templateName;

	public String cpu;

	public String ram;

	public String hdd;

	public String userName;

	public String templateId;

	public short groupNo;

	public String appName;

	public String appPath;

	public int nodeId;

	public String appCount;

	public List<String> appNameList;

	public List<String> appPathList;

	public List<String> neList;
}
