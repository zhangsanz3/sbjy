package org.jeecg.modules.finance.controller;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.UUIDGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.finance.entity.TfFinanceSubject;
import org.jeecg.modules.finance.service.ITfFinanceSubjectService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.system.util.Constants;
import org.jeecg.modules.system.util.StringUtil;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

 /**
 * @Description: 预算科目
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
@Api(tags="预算科目")
@RestController
@RequestMapping("/finance/tfFinanceSubject")
@Slf4j
public class TfFinanceSubjectController extends JeecgController<TfFinanceSubject, ITfFinanceSubjectService> {
	@Autowired
	private ITfFinanceSubjectService tfFinanceSubjectService;
	
	/**
	 * 分页列表查询
	 *
	 * @param tfFinanceSubject
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "预算科目-分页列表查询")
	@ApiOperation(value="预算科目-分页列表查询", notes="预算科目-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(TfFinanceSubject tfFinanceSubject,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		if(StringUtil.isNotEmpty(tfFinanceSubject.getProjectname())){
			tfFinanceSubject.setProjectname("*" + tfFinanceSubject.getProjectname() + "*");
		}
		QueryWrapper<TfFinanceSubject> queryWrapper = QueryGenerator.initQueryWrapper(tfFinanceSubject, req.getParameterMap());

		Page<TfFinanceSubject> page = new Page<TfFinanceSubject>(pageNo, pageSize);
		IPage<TfFinanceSubject> pageList = tfFinanceSubjectService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfFinanceSubject
	 * @return
	 */
	@AutoLog(value = "预算科目-添加")
	@ApiOperation(value="预算科目-添加", notes="预算科目-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfFinanceSubject tfFinanceSubject) {
		tfFinanceSubjectService.save(tfFinanceSubject);
		return Result.ok("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param tfFinanceSubject
	 * @return
	 */
	@AutoLog(value = "预算科目-编辑")
	@ApiOperation(value="预算科目-编辑", notes="预算科目-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfFinanceSubject tfFinanceSubject) {
		tfFinanceSubjectService.updateById(tfFinanceSubject);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "预算科目-通过id删除")
	@ApiOperation(value="预算科目-通过id删除", notes="预算科目-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfFinanceSubjectService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "预算科目-批量删除")
	@ApiOperation(value="预算科目-批量删除", notes="预算科目-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		this.tfFinanceSubjectService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "预算科目-通过id查询")
	@ApiOperation(value="预算科目-通过id查询", notes="预算科目-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfFinanceSubject tfFinanceSubject = tfFinanceSubjectService.getById(id);
		if(tfFinanceSubject==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfFinanceSubject);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param tfFinanceSubject
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TfFinanceSubject tfFinanceSubject) {
        return super.exportXls(request, tfFinanceSubject, TfFinanceSubject.class, "预算科目");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, TfFinanceSubject.class);
    }
	 /**
	  * 预算科目导入
	  *
	  * @param request
	  * @param response
	  * @return
	  */
	 @RequestMapping(value = "/importBudgetSubject", method = RequestMethod.POST)
	 public Result<?> importBudgetSubject(HttpServletRequest request, HttpServletResponse response) throws IOException {
		 Map<String,String> subjectMap = new HashMap<>();
		 subjectMap.put("地产科目","DCKM");
		 subjectMap.put("物业科目","WYKM");
		 subjectMap.put("旅游科目","LYKM");
		 subjectMap.put("酒店科目","JDKM");
		 subjectMap.put("传媒科目","CMKM");
		 MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		 Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
		 List<String> list = new ArrayList<String>();
		 Map<String, TfFinanceSubject> code_key = new HashMap<>();
		 for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
			 MultipartFile file = entity.getValue();// 获取上传文件对象
			 InputStream in = file.getInputStream();
			 String fileName = file.getOriginalFilename();
			 String realfileName = fileName.substring(0,fileName.lastIndexOf("."));
			 String suffix = fileName.substring(fileName.lastIndexOf(".") + 1);
			 Workbook book = null;
			 if (suffix.equals("xls")) {
				 book = new HSSFWorkbook(in);
			 } else if (suffix.equals("xlsx")) {
				 book = new XSSFWorkbook(in);
			 }
			 int sheetcount = book.getNumberOfSheets();//sheet数量
			 for (int i = 0; i < sheetcount; i++) {
				 Sheet sheet = book.getSheetAt(i);
				 String sheetname = sheet.getSheetName();
				 Map<Integer,String> firstlineMap = new HashMap<>();
				 for (Row row : sheet) {
					 Map<String, String> linmap = new HashMap<>();
					 int cellnum = row.getLastCellNum();
					 for (int k = 0; k < cellnum; k++) {
						 Cell cell = row.getCell(k);
						 String cellval = getKeyValue(cell);
						 if(row.getRowNum() == 0){
							 firstlineMap.put(k,cellval);
							 continue;
						 }
						 linmap.put(firstlineMap.get(k),cellval);
					 }
					 if(row.getRowNum() == 0){
						 continue;
					 }
					 if(linmap.get("级次").equals("1")){
						 list.add(linmap.get("科目编码"));
					 }
					 try {
						 TfFinanceSubject subject = new TfFinanceSubject();
						 subject.setTffsName(linmap.get("科目名称"));
						 subject.setTffsCode(linmap.get("科目编码"));
						 subject.setTffsLevel(linmap.get("级次"));
						 subject.setTffsType(linmap.get("类型"));
						 subject.setTffsSubtype(subjectMap.get(realfileName));
						 subject.setTffsSubname(realfileName);
						 code_key.put(linmap.get("科目编码"),subject);
					 }catch (Exception e){
						 e.printStackTrace();
					 }

				 }
				 for (String pcode:  list ) {
					 TfFinanceSubject parent = code_key.get(pcode);
					 parent.setId(UUIDGenerator.generate());
					 tfFinanceSubjectService.save(parent);
					 getchildren(parent, code_key);
				 }

			 }
			 try {

				 return Result.ok("文件导入成功！数据行数:" );
			 } catch (Exception e) {
				 log.error(e.getMessage(),e);
				 return Result.error("文件导入失败:"+e.getMessage());
			 } finally {
				 try {
					 file.getInputStream().close();
				 } catch (IOException e) {
					 e.printStackTrace();
				 }
			 }
		 }

		 return Result.ok("文件导入失败！");
	 }


	 //获取指定级别的儿子
	 private List<TfFinanceSubject> getchildren(TfFinanceSubject parent, Map<String, TfFinanceSubject> code_key){
		 int level = Integer.parseInt(parent.getTffsLevel())+1;
		 Set<String> set = code_key.keySet();
		 List<TfFinanceSubject> list = new ArrayList<>();
		 for (String code: set) {
			 TfFinanceSubject subjetentity = code_key.get(code);
			 if(code.startsWith(parent.getTffsCode()) && subjetentity.getTffsLevel().equals(level+"")){
				 System.out.println("P_code:"+parent.getTffsCode() +"----C_code:"+ code + "----C_level:"+subjetentity.getTffsLevel()+"----this_level:"+level);
				 subjetentity.setTffsFid(parent.getId());
				 subjetentity.setId(UUIDGenerator.generate());
				 tfFinanceSubjectService.save(subjetentity);
				 list.add(subjetentity);
			 }
		 }
//		 for (TfFinanceSubject subject : list) {
//			 getchildren(subject, code_key);
//		 }
		 return list;
	 }

	 private static String getKeyValue(Cell cell) {
		 Object obj = null;
		 switch (cell.getCellType()) {
			 case Cell.CELL_TYPE_STRING:
				 obj = cell.getStringCellValue();
				 break;
			 case Cell.CELL_TYPE_BOOLEAN:
				 obj = cell.getBooleanCellValue();
				 break;
			 case Cell.CELL_TYPE_NUMERIC:
				 obj = cell.getNumericCellValue();
				 break;
			 case Cell.CELL_TYPE_FORMULA:
				 obj = cell.getCellFormula();
				 break;
		 }
		 return obj == null ? null : obj.toString().trim();
	 }
}
