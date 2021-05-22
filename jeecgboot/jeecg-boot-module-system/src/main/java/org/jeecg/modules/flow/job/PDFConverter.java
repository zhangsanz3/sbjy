package org.jeecg.modules.flow.job;

/**
 * PDF文档转换接口
 * @author 张代浩
 *
 */
public interface PDFConverter {
	public void convert2PDF(String inputFile,String pdfFile,String extend);
	public void convert2PDF(String inputFile,String extend);

}