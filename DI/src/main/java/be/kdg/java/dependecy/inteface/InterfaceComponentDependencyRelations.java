package be.kdg.java.dependecy.inteface;

import be.kdg.java.dependecy.ComponentMaker;
import be.kdg.java.scope.Scopes;
import io.github.classgraph.ClassInfo;

public record InterfaceComponentDependencyRelations(
        ComponentMaker parent,
        ClassInfo interfaceClassInfo) implements ComponentMaker {

    @Override
    public Object makeObject() {
        return parent.makeObject();
    }

    @Override
    public String getName() {
        return interfaceClassInfo.getName();
    }

    @Override
    public Class<?> loadClass() {
        return interfaceClassInfo.loadClass();
    }

    @Override
    public void destroy(Scopes scopes) {
        parent.destroy(scopes);
    }
}
