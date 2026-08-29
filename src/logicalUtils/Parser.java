package logicalUtils;

public interface Parser<T> {
    //uso T (generic type)
    //convenzionale
    //La T casta a "s" argomento della regola descritta sotto
    // ATTENTO: è molto sensibile (usa solo Integer Character Double ecc)
    T parse(String s);
}
