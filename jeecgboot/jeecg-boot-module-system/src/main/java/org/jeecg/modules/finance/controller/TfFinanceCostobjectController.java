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
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.finance.entity.TfFinanceCostobject;
import org.jeecg.modules.finance.entity.TfFinanceSubject;
import org.jeecg.modules.finance.entity.TfProject;
import org.jeecg.modules.finance.service.ITfFinanceCostobjectService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.finance.service.ITfProjectService;
import org.jeecg.modules.system.entity.SysDepart;
import org.jeecg.modules.system.service.ISysDepartService;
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
import org.jeecg.common.aspect.annotation.PermissionData;

 /**
 * @Description: 成本对象科目表
 * @Author: jeecg-boot
 * @Date:   2020-06-01
 * @Version: V1.0
 */
@Api(tags="成本对象科目表")
@RestController
@RequestMapping("/finance/tfFinanceCostobject")
@Slf4j
public class TfFinanceCostobjectController extends JeecgController<TfFinanceCostobject, ITfFinanceCostobjectService> {
	@Autowired
	private ITfFinanceCostobjectService tfFinanceCostobjectService;

	 @Autowired
	 private ISysDepartService sysDepartService;
	 @Autowired
	 private ITfProjectService tfProjectService;
	/**
	 * 分页列表查询
	 *
	 * @param tfFinanceCostobject
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "成本对象科目表-分页列表查询")
	@ApiOperation(value="成本对象科目表-分页列表查询", notes="成本对象科目表-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "finance/TfFinanceCostobjectList")
	public Result<?> queryPageList(TfFinanceCostobject tfFinanceCostobject,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfFinanceCostobject> queryWrapper = QueryGenerator.initQueryWrapper(tfFinanceCostobject, req.getParameterMap());
		Page<TfFinanceCostobject> page = new Page<TfFinanceCostobject>(pageNo, pageSize);
		IPage<TfFinanceCostobject> pageList = tfFinanceCostobjectService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfFinanceCostobject
	 * @return
	 */
	@AutoLog(value = "成本对象科目表-添加")
	@ApiOperation(value="成本对象科目表-添加", notes="成本对象科目表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfFinanceCostobject tfFinanceCostobject) {
		tfFinanceCostobjectService.save(tfFinanceCostobject);
		return Result.ok("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param tfFinanceCostobject
	 * @return
	 */
	@AutoLog(value = "成本对象科目表-编辑")
	@ApiOperation(value="成本对象科目表-编辑", notes="成本对象科目表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfFinanceCostobject tfFinanceCostobject) {
		tfFinanceCostobjectService.updateById(tfFinanceCostobject);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "成本对象科目表-通过id删除")
	@ApiOperation(value="成本对象科目表-通过id删除", notes="成本对象科目表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		tfFinanceCostobjectService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "成本对象科目表-批量删除")
	@ApiOperation(value="成本对象科目表-批量删除", notes="成本对象科目表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.tfFinanceCostobjectService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "成本对象科目表-通过id查询")
	@ApiOperation(value="成本对象科目表-通过id查询", notes="成本对象科目表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfFinanceCostobject tfFinanceCostobject = tfFinanceCostobjectService.getById(id);
		if(tfFinanceCostobject==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfFinanceCostobject);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param tfFinanceCostobject
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TfFinanceCostobject tfFinanceCostobject) {
        return super.exportXls(request, tfFinanceCostobject, TfFinanceCostobject.class, "成本对象科目表");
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
        return super.importExcel(request, response, TfFinanceCostobject.class);
    }

    private Map<String,Object> getEntityCompanyMap(){
		Map<String,Object> qmap = new HashMap<>();
		qmap.put("org_type","1");
		Collection<SysDepart> deplist = sysDepartService.listByMap(qmap);
    	Map<String,Object> map = new HashMap<>();
		for (SysDepart dep: deplist ) {
			map.put(dep.getDepartName(), dep.getId());
		}
		return map;
	}
	 private Map<String,Object> getEntityProjectMap(){
		 Collection<TfProject> projectlist = tfProjectService.list();
		 Map<String,Object> map = new HashMap<>();
		 for (TfProject p: projectlist ) {
			 map.put(p.getTfpName(), p.getId());
		 }
		 return map;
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

		 Map<String,Object> companyenityMap = getEntityCompanyMap();
		 Map<String,Object> projectenityMap = getEntityProjectMap();
		 MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		 Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
		 List<TfFinanceCostobject> list = new ArrayList<TfFinanceCostobject>();
		 for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
			 MultipartFile file = entity.getValue();// 获取上传文件对象
			 InputStream in = file.getInputStream();
			 String fullfileName = file.getOriginalFilename();
			 String suffix = fullfileName.substring(fullfileName.lastIndexOf(".") + 1);
			 Workbook book = null;
			 if (suffix.equals("xls")) {
				 book = new HSSFWorkbook(in);
			 } else if (suffix.equals("xlsx")) {
				 book = new XSSFWorkbook(in);
			 }
			 Sheet sheet = book.getSheetAt(0);
			 String sheetname = sheet.getSheetName();
			 Map<Integer, String> firstlineMap = new HashMap<>();
			 for (Row row : sheet) {
				 if (row.getRowNum() < 2) {
					 continue;
				 }
				 try {
				 	 Cell cell =  row.getCell(0);
				 	 if(cell == null || cell.equals("")){
				 	 	continue;
					 }
					 String pname = getKeyValue(cell);
					 String companyName = getKeyValue(row.getCell(1));
					 if(pname == null || companyName == null){
					 	continue;
					 }
					 System.out.println("--->"+pname+"---->"+companyName);
					 String companyId = companyenityMap.get(companyName).toString();
					 String projectId = projectenityMap.get(pname).toString();

					 String costName = getKeyValue(row.getCell(2));
					 String [] items = costName.split("、");
					 String title = "";
					 for (String item : items ) {
					 	if(item.contains("住宅：")){
							title = "住宅:";
							item = item.replace("住宅：","");
						}
						 if(item.contains("商业：")){
							 title = "商业:";
							 item = item.replace("商业：","");
						 }
						 if(item.contains("别墅：")){
							 title = "别墅:";
							 item = item.replace("别墅：","");
						 }
						 System.out.println(item);
						 TfFinanceCostobject costobject = new TfFinanceCostobject();
						 costobject.setTffcCompany(companyId);
						 costobject.setTffcPname(projectId);
						 costobject.setTffcConstname(title + item);
						 costobject.setTffcCostcode(StringUtil.converterToFirstSpell(item));
						 list.add(costobject);
					 }


				 } catch (Exception e) {
					 e.printStackTrace();
				 }

			 }
			 try {
				 tfFinanceCostobjectService.saveBatch(list);
				 return Result.ok("文件导入成功！数据行数:" + list.size());
			 } catch (Exception e) {
				 log.error(e.getMessage(), e);
				 return Result.error("文件导入失败:" + e.getMessage());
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
