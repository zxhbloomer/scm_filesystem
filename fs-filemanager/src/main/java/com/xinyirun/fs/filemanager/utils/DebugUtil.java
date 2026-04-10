package com.xinyirun.fs.filemanager.utils;

import com.xinyirun.fs.filemanager.config.StorageProperties;
import org.springframework.beans.factory.annotation.Autowired;

public class DebugUtil {
	
	@Autowired
    StorageProperties prop;

	public DebugUtil() {
		// TODO Auto-generated constructor stub
	}

	public static void debug(String str){
			System.out.println(str);
	}
}
