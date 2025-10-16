package top.mf.generator.controller;

import lombok.RequiredArgsConstructor;
import top.mf.generator.domain.CustomGenCodeBo;
import top.mf.generator.domain.R;
import top.mf.generator.service.impl.CodeGenService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 代码生成测试
 */
@RestController
@RequestMapping("gen")
@RequiredArgsConstructor
public class TestController {
  private final   CodeGenService codeGenService;

  @GetMapping("generateCode")
    public R generateCode(CustomGenCodeBo customGenCodeBo){
        codeGenService.test1();
        return R.ok();
    }
}
