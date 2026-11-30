package mxrlin.config.namemaps;

abstract class GenericCase extends DefaultTokenizer{

    private final char betweenWords;
    public GenericCase(char betweenWords){
        this.betweenWords = betweenWords;
    }

    @Override
    public String toName(String[] list) {
        if (list == null || list.length == 0) {
            return "";
        }
        StringBuilder stringBuilder = new StringBuilder();
        for (String s : list) {
            stringBuilder.append(s.toLowerCase()).append(String.valueOf(betweenWords));
        }
        return stringBuilder.toString();
    }
}
