public class Android05
{
    public static void main(String[] args) {
     String argument01 = "i]\rD\u0004\u0015\u0017\u0004_~\u0002\u0006`HZ@UBY\\Ku\u0002O2\u0003_MQB\u0010\u0007G~\u0004Q";
     String argument02 = "PentesterLab";
     String result = key(argument01, argument02);
     System.out.println(result);
     }
    
     // Méthode statique key() pour retourner la clef
    public static String key(String argument01, String argument02) {
        byte[] bytes = argument01.getBytes();
        byte[] bytes2 = argument02.getBytes();
        byte[] bArr = new byte[bytes.length];
        for (int i = 0; i < bytes.length; i++) {
            bArr[i] = (byte) (bytes[i] ^ bytes2[i % bytes2.length]);
        }
        return new String(bArr);
    }
}

