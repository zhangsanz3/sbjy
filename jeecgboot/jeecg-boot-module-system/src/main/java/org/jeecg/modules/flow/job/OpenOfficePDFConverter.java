package org.jeecg.modules.flow.job;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import org.artofsolving.jodconverter.OfficeDocumentConverter;
import org.artofsolving.jodconverter.office.DefaultOfficeManagerConfiguration;
import org.artofsolving.jodconverter.office.OfficeManager;
import org.jeecg.common.attachment.entity.Attachment;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.util.DateUtils;
import org.jeecg.modules.attachment.service.IAttachmentService;
import org.jeecg.modules.flow.entity.TsFlowformtask;
import org.jeecg.modules.flow.service.ITsFlowformtaskService;
import org.jeecgframework.poi.exception.excel.ExcelExportException;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import lombok.extern.slf4j.Slf4j;


/**
 * OFFICE文档转换服务类
 * 
 * @author 张代浩
 * 
 */
@Slf4j
public class OpenOfficePDFConverter implements PDFConverter,Job {

	private static OfficeManager officeManager;
	/** OpenOffice安装根目录 */
	//private static String OFFICE_HOME ="C://Program Files (x86)//OpenOffice 4";
	private static String OFFICE_HOME ="//usr//lib64//libreoffice";
	private static int[] port = { 8100 };

	@Autowired
	private IAttachmentService attachmentService;
	@Override
	public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {

		log.info(String.format(" Jeecg-Boot 流程结束定时任务 Attachment 开始!  时间:" + DateUtils.getTimestamp()));

		try {
				// 1.读取同步数据，只查询未发送的和发送失败不超过次数的
				QueryWrapper<Attachment> queryWrapper = new QueryWrapper<Attachment>();
				queryWrapper.eq("version", "N");
				List<Attachment> atts = attachmentService.list(queryWrapper);
				List<Attachment> satt = new ArrayList<Attachment>();
				// 2.处理业务逻辑
				for (Attachment att : atts) {
					if(att.getExtend().equals("pdf")) {
						continue;
					}
					String filename = att.getFilenameO();
					att.setPath( getFilePrefix2(filename) + ".pdf");
					att.setVersion("Y");
					convert2PDF(filename,att.getExtend());
					satt.add(att);
				}
				attachmentService.saveOrUpdateBatch(satt);
				throw new Exception("df");
		} catch (Exception e) {
			e.printStackTrace();
			/*
			 * // 修复分母，所以下次这个作业运行它不会再失败 JobExecutionException e2 = new
			 * JobExecutionException(e);
			 * 
			 * // 这个工作会立即重新启动 e2.setRefireImmediately(true);
			 */
		}

		log.info(String.format(" Jeecg-Boot 流程结束定时任务 Attachment 结束!  时间:" + DateUtils.getTimestamp()));
	}
	
	public void convert2PDF(String inputFile, String pdfFile, String extend) {
//		if (extend.equals("txt")) {
//
//			String odtFile = FileUtils.getFilePrefix(inputFile) + ".odt";
//			if (new File(odtFile).exists()) {
//				log.info("odt文件已存在！");
//				inputFile = odtFile;
//			} else {
//				try {
//					FileUtils.copyFile(inputFile, odtFile);
//					inputFile = odtFile;
//				} catch (FileNotFoundException e) {
//					log.info("Odt文档不存在！");
//					e.printStackTrace();
//				}
//			}
//
//		}
		startService();
		//pdfFile = pdfFile.replaceAll(" ", "").replaceAll("　", "");
		log.info(String.format("进行文档转换转换:" + inputFile + " --> " + pdfFile));
		OfficeDocumentConverter converter = new OfficeDocumentConverter(
				officeManager);
		try {
			/*
			 * if (inputFile.contains("\\")) { inputFile = inputFile.replaceAll("\\", "/");
			 * }
			 */
			/*
			 * int tmp = inputFile.lastIndexOf("/"); String toFile =
			 * inputFile.substring(0,tmp-33)+inputFile.substring(tmp+1);
			 */
			File ori = new File(inputFile);
			File pdf = new File(pdfFile);
			//File to = new File(toFile);
			converter.convert(ori, pdf);
			//ori.renameTo(to);
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException("文件转换异常");
			// TODO: handle exception
		}finally {
			
			stopService();
			log.info("进行文档转换转换---- 结束----");
		}
		
	}

	public void convert2PDF(String inputFile, String extend) {
		//inputFile = inputFile.replaceAll(" ", "").replaceAll("　", "");
		String pdfFile = getFilePrefix2(inputFile) + ".pdf";
		convert2PDF(inputFile, pdfFile, extend);

	}
	public static String getFilePrefix2(String fileName) {
		int splitIndex = fileName.lastIndexOf(".");
		return fileName.substring(0, splitIndex);
	}
	public static void startService() {
		DefaultOfficeManagerConfiguration configuration = new DefaultOfficeManagerConfiguration();
		try {
			// 准备启动服务
			configuration.setOfficeHome(OFFICE_HOME);// 设置OpenOffice.org安装目录
			// 设置转换端口，默认为8100
			configuration.setPortNumbers(port);
			// 设置任务执行超时为5分钟
			configuration.setTaskExecutionTimeout(1000 * 60 * 5L);
			// 设置任务队列超时为24小时
			configuration.setTaskQueueTimeout(1000 * 60 * 60 * 24L);

			officeManager = configuration.buildOfficeManager();
			officeManager.start(); // 启动服务
			System.out.println("----------------------------office转换服务启动成功!------------------------");
			log.info("office转换服务启动成功!");
		} catch (Exception ce) {
			log.info("office转换服务启动失败!详细信息:" + ce);
		}
	}

	public static void stopService() {
		log.info("关闭office转换服务....");
		if (officeManager != null) {
			officeManager.stop();
		}
		log.info("关闭office转换成功!");
	}
	public static void main(String[] args) {
		new OpenOfficePDFConverter().convert2PDF("C:\\Users\\lxx\\Desktop\\test.docx","docx");
	}
}
