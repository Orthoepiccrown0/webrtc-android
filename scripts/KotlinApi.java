import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.jar.JarInputStream;
import java.util.stream.Collectors;
import java.util.zip.ZipFile;
import kotlin.metadata.*;
import kotlin.metadata.jvm.*;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;

import static kotlin.metadata.Attributes.*;

// Read the published AARs without loading Android classes or executing application code.
class KotlinApi {
    private static final Set<String> entries = new TreeSet<>();

    public static void main(String[] modules) throws IOException {
        for (String module : modules) {
            var path = Path.of(module, "build/outputs/aar", module + "-release.aar");
            try (var aar = new ZipFile(path.toFile())) {
                var classes = aar.getEntry("classes.jar");
                if (classes == null) continue;
                try (var jar = new JarInputStream(aar.getInputStream(classes))) {
                    for (var entry = jar.getNextJarEntry(); entry != null; entry = jar.getNextJarEntry()) {
                        if (!entry.getName().endsWith(".class")) continue;
                        var reader = new ClassReader(jar);
                        String owner = reader.getClassName().replace('/', '.');
                        String outer = owner.substring(owner.lastIndexOf('.') + 1).split("[$]", 2)[0];
                        if (owner.contains("$$serializer") ||
                                Set.of("CallCommand", "CallService", "ForegroundCallBridge").contains(outer)) continue;
                        String pkg = owner.substring(0, owner.lastIndexOf('.') + 1);
                        if (!Set.of("com.epiccrown.directstream.", "com.epiccrown.directstream.api.",
                                "com.epiccrown.directstream.ui.", "com.epiccrown.directstream.firebase.").contains(pkg)) continue;
                        inspect(module + " " + owner, reader);
                    }
                }
            }
        }
        Files.createDirectories(Path.of("build"));
        Files.write(Path.of("build/kotlin.api"), entries);
    }

    private static void inspect(String owner, ClassReader reader) {
        var node = new ClassNode();
        reader.accept(node, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        if (node.visibleAnnotations == null) return;
        for (var annotation : node.visibleAnnotations) {
            if (!annotation.desc.equals("Lkotlin/Metadata;")) continue;
            var fields = new HashMap<String, Object>();
            for (int i = 0; i < annotation.values.size(); i += 2)
                fields.put((String) annotation.values.get(i), annotation.values.get(i + 1));
            int[] version = ((List<?>) fields.get("mv")).stream().mapToInt(v -> (int) v).toArray();
            var metadata = KotlinClassMetadata.readStrict(JvmMetadataUtil.Metadata(
                    (Integer) fields.get("k"), version, strings(fields.get("d1")), strings(fields.get("d2")),
                    (String) fields.get("xs"), (String) fields.get("pn"), (Integer) fields.get("xi")));
            int previousSize = entries.size();
            KmDeclarationContainer declarations;
            if (metadata instanceof KotlinClassMetadata.Class cls) {
                var klass = cls.getKmClass();
                if (!exported(getVisibility(klass))) return;
                declarations = klass;
                entries.add(owner + " class");
                for (var ctor : klass.getConstructors())
                    if (exported(getVisibility(ctor))) entries.add(owner + " constructor" + params(ctor.getValueParameters()));
            } else if (metadata instanceof KotlinClassMetadata.FileFacade file) {
                declarations = file.getKmPackage();
            } else if (metadata instanceof KotlinClassMetadata.MultiFileClassPart part) {
                declarations = part.getKmPackage();
                owner = owner.substring(0, owner.indexOf(' ') + 1) + part.getFacadeClassName().replace('/', '.');
            } else return;
            for (var fn : declarations.getFunctions())
                if (exported(getVisibility(fn)) && getKind(fn) != MemberKind.SYNTHESIZED) entries.add(owner + " fun " + receiver(fn.getReceiverParameterType())
                        + fn.getName() + params(fn.getValueParameters()) + ": " + type(fn.getReturnType()));
            for (var prop : declarations.getProperties())
                if (exported(getVisibility(prop))) entries.add(owner + (isVar(prop) ? " var " : " val ")
                        + receiver(prop.getReceiverParameterType()) + prop.getName() + ": " + type(prop.getReturnType()));
            for (var alias : declarations.getTypeAliases())
                if (exported(getVisibility(alias))) entries.add(owner + " typealias " + alias.getName()
                        + " = " + type(alias.getUnderlyingType()));
            if (declarations instanceof KmPackage && entries.size() > previousSize)
                entries.add(owner + " facade");
        }
    }

    private static String[] strings(Object value) {
        return value == null ? null : ((List<?>) value).toArray(String[]::new);
    }

    private static boolean exported(Visibility visibility) {
        return visibility == Visibility.PUBLIC || visibility == Visibility.PROTECTED;
    }

    private static String receiver(KmType type) {
        return type == null ? "" : type(type) + ".";
    }

    private static String params(List<KmValueParameter> parameters) {
        return parameters.stream().map(p -> p.getName() + ": " + type(p.getType())
                + (getDeclaresDefaultValue(p) ? " = ..." : "")).collect(Collectors.joining(", ", "(", ")"));
    }

    private static String type(KmType type) {
        var classifier = type.getClassifier();
        String name = classifier instanceof KmClassifier.Class c ? c.getName()
                : classifier instanceof KmClassifier.TypeAlias a ? a.getName()
                : "T" + ((KmClassifier.TypeParameter) classifier).getId();
        if (!type.getArguments().isEmpty())
            name += type.getArguments().stream().map(arg -> arg.getType() == null ? "*" : type(arg.getType()))
                    .collect(Collectors.joining(", ", "<", ">"));
        return name.replace('/', '.') + (isNullable(type) ? "?" : "");
    }
}
