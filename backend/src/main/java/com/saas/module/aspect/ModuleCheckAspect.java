package com.saas.module.aspect;

import com.saas.core.exception.ApiException;
import com.saas.module.annotation.RequiresModule;
import com.saas.module.service.ModuleService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ModuleCheckAspect {

    private final ModuleService moduleService;

    public ModuleCheckAspect(ModuleService moduleService) {
        this.moduleService = moduleService;
    }

    @Around("@annotation(requiresModule) || @within(requiresModule)")
    public Object checkModule(ProceedingJoinPoint joinPoint, RequiresModule requiresModule) throws Throwable {
        String moduleCode = requiresModule.value();

        if (!moduleService.isModuleEnabled(moduleCode)) {
            throw ApiException.forbidden("Module '" + moduleCode + "' is not enabled for this tenant");
        }

        return joinPoint.proceed();
    }
}

