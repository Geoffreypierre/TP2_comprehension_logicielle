package visitor;

import spoon.reflect.code.CtInvocation;
import spoon.reflect.declaration.CtMethod;
import spoon.reflect.visitor.CtScanner;

public class MethodInvocationVisitor extends CtScanner {

    private String currentMethod = "";

    @Override
    public <T> void visitCtMethod(CtMethod<T> method) {
        if (method.getDeclaringType() != null) {
            currentMethod = method.getDeclaringType().getQualifiedName() + "." + method.getSimpleName();
        }
        super.visitCtMethod(method);
    }

    @Override
    public <T> void visitCtInvocation(CtInvocation<T> invocation) {
        if (invocation.getExecutable() != null &&
                invocation.getExecutable().getDeclaringType() != null) {

            String calledMethod = invocation.getExecutable().getDeclaringType().getQualifiedName()
                    + "." + invocation.getExecutable().getSimpleName();

            if (!currentMethod.isEmpty()) {
                CallGraph.addMethodCall(currentMethod, calledMethod);
            }
        }
        super.visitCtInvocation(invocation);
    }
}