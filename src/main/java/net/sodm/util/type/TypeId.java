package net.sodm.util.type;

import net.sodm.util.token.TokenType;

import java.util.List;

public abstract sealed class TypeId permits TypeId.ArrayId, TypeId.ClassId, TypeId.FunctionTypeId, TypeId.NoneableId, TypeId.PrimitiveId, TypeId.TupleId {
    private TypeId() {}

    public static final class PrimitiveId extends TypeId {
        private final TokenType tokenType;

        public PrimitiveId(TokenType tokenType) {
            this.tokenType = tokenType;
        }

        public TokenType getTokenType() {
            return tokenType;
        }

        @Override
        public String id() {
            return tokenType.toString();
        }

        @Override
        public String toString() {
            return id();
        }
    }

    public static final class ClassId extends TypeId {
        private final String name;
        private final List<TypeId> arguments;

        public ClassId(String name, List<TypeId> arguments) {
            this.name = name;
            this.arguments = arguments;
        }

        public ClassId(String name) {
            this(name, List.of());
        }

        public List<TypeId> getArguments() {
            return arguments;
        }

        @Override
        public String id() {
            return name;
        }

        @Override
        public String toString() {
            return id();
        }
    }

    public static final class ArrayId extends TypeId {
        private final TypeId elementId;

        public ArrayId(TypeId elementId) {
            this.elementId = elementId;
        }

        public TypeId getElementId() {
            return elementId;
        }

        @Override
        public String id() {
            return elementId.id() + "[]";
        }

        @Override
        public String toString() {
            return id();
        }

        public static ArrayId of(TypeId elementId, int dimensions) {
            ArrayId typeId = new ArrayId(elementId);
            for (int i = 1; i < dimensions; i++)
                typeId = typeId.arrayOf();
            return typeId;
        }
    }

    public static final class TupleId extends TypeId {
        private final TypeId elementType;

        public TupleId(TypeId elementType) {
            this.elementType = elementType;
        }

        public TypeId getElementType() {
            return elementType;
        }

        @Override
        public String id() {
            return elementType + "()";
        }

        @Override
        public String toString() {
            return id();
        }
    }

    public static final class FunctionTypeId extends TypeId {
        private final List<TypeId> paramTypes;
        private final TypeId returnType;

        private final String id;

        public FunctionTypeId(List<TypeId> paramTypes, TypeId returnType) {
            this.paramTypes = paramTypes;
            this.returnType = returnType;

            StringBuilder builder = new StringBuilder("(");
            for (int i = 0; i < paramTypes.size(); i++) {
                builder.append(paramTypes.get(i));
                if (i != paramTypes.size() - 1)
                    builder.append(",");
            }
            builder.append("):").append(returnType.id());
            this.id = builder.toString();
        }

        public List<TypeId> getParamTypes() {
            return paramTypes;
        }

        public TypeId getReturnType() {
            return returnType;
        }

        @Override
        public String id() {
            return id;
        }

        @Override
        public String toString() {
            return id();
        }
    }

    public static final class NoneableId extends TypeId {

        private final TypeId inner;

        public NoneableId(TypeId inner) {
            this.inner = inner;
        }

        public TypeId getInner() {
            return inner;
        }

        @Override
        public String id() {
            return inner.id() + "?";
        }

        @Override
        public String toString() {
            return id();
        }
    }

    public abstract String id();

    public ArrayId arrayOf() {
        return new ArrayId(this);
    }
}
