package com.xinyirun.fs.filemanager.interfaces;

import com.xinyirun.fs.filemanager.file.UploadFileExt;
import com.xinyirun.fs.filemanager.file.UploadResult;

public interface FileListener {
	
	UploadResult Store(UploadFileExt ufe);
	void Download(String fileKeyorName);
	
}
